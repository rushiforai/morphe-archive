// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.messenger;

import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Saves the media of each story that is viewed. Field names change between builds, so the card is searched by value. */
public final class MessengerStories {
    static final String KEY = "savestories";
    private static final String FOLDER = "Messenger stories/";
    private static final Pattern SIZE = Pattern.compile("[sp](\\d{2,4})x(\\d{2,4})");
    private static final Set<String> SEEN = Collections.synchronizedSet(new HashSet<>());

    private MessengerStories() {}

    public static void viewed(Object card) {
        Context context = MessengerSettings.context();
        if (card == null || context == null || !MessengerSettings.on(KEY)) return;
        new Thread(() -> save(context, card), "kzx-story-save").start();
    }

    private static void save(Context context, Object card) {
        try {
            List<String> links = new ArrayList<>();
            collect(card, 0, new IdentityHashMap<>(), links);
            String link = pick(links);
            if (link == null) return;
            Uri uri = Uri.parse(link);
            String name = MessengerMedia.fileName(uri.getLastPathSegment());
            if (name == null || !SEEN.add(name)) return;
            DownloadManager downloads = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            downloads.enqueue(new DownloadManager.Request(uri)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, FOLDER + name)
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_HIDDEN));
        } catch (Exception error) {
            Log.w("KzxMessenger", "story save failed: " + error.getClass().getSimpleName());
        }
    }

    /** Gathers media links reachable from the card. Author objects are skipped so avatars are not saved. */
    static void collect(Object value, int depth, Map<Object, Boolean> visited, List<String> links) {
        if (value == null || depth > 5 || visited.size() > 600) return;
        if (value instanceof String || value instanceof Uri) {
            String text = String.valueOf(value);
            if (text.startsWith("https://")) links.add(text);
            return;
        }
        if (visited.put(value, true) != null) return;
        if (value instanceof Iterable) {
            for (Object item : (Iterable<?>) value) collect(item, depth + 1, visited, links);
            return;
        }
        if (value instanceof Map) {
            for (Object item : ((Map<?, ?>) value).values()) collect(item, depth + 1, visited, links);
            return;
        }
        for (Class<?> type = value.getClass(); type != null; type = type.getSuperclass()) {
            String owner = type.getName();
            if (owner.startsWith("java.") || owner.startsWith("android.") || type.getSimpleName().contains("User")) return;
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    field.setAccessible(true);
                    collect(field.get(value), depth + 1, visited, links);
                } catch (Exception hidden) {
                    // An unreadable field only narrows the search.
                }
            }
        }
    }

    /** A video wins; otherwise the largest picture, where a link without a size marker is the original. */
    static String pick(List<String> links) {
        String best = null;
        int bestSize = -1;
        for (String link : links) {
            int query = link.indexOf('?');
            String path = query < 0 ? link : link.substring(0, query);
            int host = path.indexOf('/', 8);
            if (host < 0 || !(path.substring(8, host).endsWith(".fbcdn.net"))) continue;
            if (path.endsWith(".mp4")) return link;
            if (!(path.endsWith(".jpg") || path.endsWith(".png") || path.endsWith(".webp"))) continue;
            Matcher marker = SIZE.matcher(link);
            int size = marker.find() ? Integer.parseInt(marker.group(1)) * Integer.parseInt(marker.group(2)) : Integer.MAX_VALUE;
            if (size > bestSize) {
                best = link;
                bestSize = size;
            }
        }
        return best;
    }
}
