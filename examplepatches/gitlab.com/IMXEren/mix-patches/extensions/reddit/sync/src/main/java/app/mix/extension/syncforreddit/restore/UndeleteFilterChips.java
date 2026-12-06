/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.restore;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Wires the feed filter chip that the patch injects into Sync's subreddit and profile chip rows.
 */
@SuppressWarnings("unused")
public final class UndeleteFilterChips {
    private static final String TAG = "mix_undelete_filter";
    private static final String[] NOT_A_NAME =
            {"null", "hot", "new", "top", "rising", "controversial", "gilded", "random", "relevance",
                    "comments", "default", "best", "popular"};
    private static final Map<View, BoundFeed> feeds = new WeakHashMap<>();
    private static long sequence;

    private UndeleteFilterChips() {
    }

    public static String feedFor(View row) {
        View root = row.getRootView();
        BoundFeed shown = null;
        BoundFeed attached = null;
        synchronized (feeds) {
            for (Map.Entry<View, BoundFeed> entry : feeds.entrySet()) {
                View chipGroup = entry.getKey();
                if (!chipGroup.isAttachedToWindow() || chipGroup.getRootView() != root) continue;
                BoundFeed bound = entry.getValue();
                if (attached == null || attached.sequence < bound.sequence) attached = bound;
                if (chipGroup.isShown() && (shown == null || shown.sequence < bound.sequence)) {
                    shown = bound;
                }
            }
        }
        return shown != null ? shown.name : attached == null ? null : attached.name;
    }

    public static void installProfile(Object group, String route) {
        install(group, "user", name(route, 2));
    }

    public static void installSubreddit(Object group, String route) {
        install(group, "r", firstName(route));
    }

    private static void install(Object group, String kind, String name) {
        if (!(group instanceof ViewGroup) || name == null) return;
        ViewGroup chips = (ViewGroup) group;
        View chip = chips.findViewWithTag(TAG);
        if (chip == null) return;
        String feed = kind + ":" + name.toLowerCase(Locale.ROOT);
        synchronized (feeds) {
            feeds.put(chips, new BoundFeed(feed, ++sequence));
        }
        chip.setOnClickListener(view -> show(view.getContext(), feed));
        if (chip.getVisibility() != View.VISIBLE) chip.setVisibility(View.VISIBLE);
    }

    private static final class BoundFeed {
        final String name;
        final long sequence;

        BoundFeed(String name, long sequence) {
            this.name = name;
            this.sequence = sequence;
        }
    }

    /** Wires the post options sheet's Restore filter row: the comment filter of that post's thread. */
    public static void attachThreadFilter(View sheet, String link, String subreddit, String id) {
        View row = sheet == null ? null : sheet.findViewWithTag("mix_restore_filter");
        if (row == null || id == null || id.isEmpty()) return;
        row.setOnClickListener(view -> show(view.getContext(), "Restore filter",
                UndeleteSettings.commentMarkerLabels(), UndeleteSettings.threadMarkers(id),
                marker -> UndeleteSettings.allowsComment(marker, null),
                markers -> UndeleteSettings.setThreadMarkers(id, markers)));
    }

    // java.util.function needs Android 7.
    private interface Default {
        boolean allows(String marker);
    }

    private interface Store {
        void save(Set<String> markers);
    }

    private static void show(Context context, String feed) {
        show(context, "Undelete filter", UndeleteSettings.markerLabels(), UndeleteSettings.feedMarkers(feed),
                marker -> UndeleteSettings.allows(marker, null),
                markers -> UndeleteSettings.setFeedMarkers(feed, markers));
    }

    private static void show(Context context, String title, Map<String, String> labels, Set<String> override,
                             Default byDefault, Store store) {
        List<String> markers = new ArrayList<>(labels.keySet());
        boolean[] checked = new boolean[markers.size()];
        for (int i = 0; i < markers.size(); i++) {
            checked[i] = override == null ? byDefault.allows(markers.get(i)) : override.contains(markers.get(i));
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(override == null ? title + " (default)" : title);
        builder.setMultiChoiceItems(labels.values().toArray(new CharSequence[0]), checked,
                (dialog, which, isChecked) -> checked[which] = isChecked);
        builder.setPositiveButton("Apply", (dialog, which) -> {
            Set<String> selected = new LinkedHashSet<>();
            for (int i = 0; i < checked.length; i++) {
                if (checked[i]) selected.add(markers.get(i));
            }
            store.save(selected);
            reload(context);
        });
        builder.setNeutralButton("Default", (dialog, which) -> {
            store.save(null);
            reload(context);
        });
        builder.setNegativeButton(android.R.string.cancel, null);
        builder.show();
    }

    private static void reload(Context context) {
        if (!(context instanceof Activity)) return;
        ((Activity) context).runOnUiThread(() -> {
            Activity activity = (Activity) context;
            activity.recreate();
        });
    }

    private static String name(String route, int index) {
        if (route == null) return null;
        String[] parts = route.split("###");
        if (parts.length > index && !isBlank(parts[index])) return parts[index].trim();
        for (int i = 1; i < parts.length; i++) {
            if (!isName(parts[i])) continue;
            return parts[i].trim();
        }
        return null;
    }

    private static String firstName(String route) {
        if (route == null) return null;
        for (String part : route.split("###")) {
            if (isName(part)) return part.trim();
        }
        return null;
    }

    private static boolean isName(String token) {
        if (isBlank(token)) return false;
        String value = token.trim().toLowerCase(Locale.ROOT);
        for (String reserved : NOT_A_NAME) {
            if (reserved.equals(value) || value.startsWith("t=")) return false;
        }
        return true;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
