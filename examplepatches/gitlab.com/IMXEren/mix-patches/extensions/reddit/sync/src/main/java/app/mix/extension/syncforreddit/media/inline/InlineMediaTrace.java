/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.media.inline;

import android.view.View;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import app.mix.extension.reddit.Diagnostics;

/**
 * Inline-media events for Diagnostics' detailed tracing. Rows, spans and media are named by small
 * numbers handed out here, never by their content or address.
 */
public final class InlineMediaTrace {
    private static final String TAG = "MixSyncMediaTrace";
    private static final Map<Object, Integer> OBJECTS = new WeakHashMap<>();
    private static final Map<String, Integer> MEDIA = new LinkedHashMap<String, Integer>(32, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Integer> entry) {
            return size() > 128;
        }
    };
    private static int next = 1;

    private InlineMediaTrace() { }

    private static int id(Object value) {
        if (value == null) return 0;
        Integer existing = OBJECTS.get(value);
        if (existing != null) return existing;
        int assigned = next++;
        OBJECTS.put(value, assigned);
        return assigned;
    }

    private static int media(String media) {
        if (media == null) return 0;
        Integer existing = MEDIA.get(media);
        if (existing != null) return existing;
        int assigned = next++;
        MEDIA.put(media, assigned);
        return assigned;
    }

    /** For a span drawn before Sync has given it its view (row=0). */
    public static void unbound(Object span, String media, String event, int flags) {
        if (!Diagnostics.tracing()) return;
        synchronized (InlineMediaTrace.class) {
            Diagnostics.trace(TAG, "row=0 span=" + id(span) + " media=" + media(media)
                    + " event=" + event + " flags=" + flags);
        }
    }

    public static void event(View view, Object span, String media, String event, int flags) {
        if (!Diagnostics.tracing() || view == null) return;
        synchronized (InlineMediaTrace.class) {
            Diagnostics.trace(TAG, "row=" + id(view) + " span=" + id(span) + " media=" + media(media)
                    + " event=" + event + " flags=" + flags);
        }
    }
}
