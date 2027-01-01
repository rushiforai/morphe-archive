/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.captions;

import android.os.SystemClock;
import androidx.annotation.Nullable;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.Logger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Dramas in a picked language (#18). A drama carries no dub tracks for the dub list to choose
 * from: PineDrama's server sends each drama as its own copy per language, with the voice and the
 * subtitles built in, and only the app language switched them. With Force dub on and a language
 * first in Dub priority, the requests to the drama endpoints ask for that language, so the
 * server can send that copy. Every other request keeps the app's language, so PineDrama's own
 * text doesn't change.
 *
 * <p>The region spoof's common-parameter hooks call in here: {@link #mark} with each request's
 * path, {@link #apply} with its parameters once they're built, and {@link #done} after.
 */
public final class DramaLanguage {
    /** Path starts of the endpoints that serve dramas, their episodes and their lists. */
    static final String[] DRAMA_PATHS = {
            "/tiktok/md/", "/tiktok/feed/mini_drama/", "/tiktok/v1/paid_content/", "/tiktok/v1/mix/",
    };
    /** The request fields that carry the app's language. One PineDrama left out stays out. */
    static final String[] LANGUAGE_FIELDS = {"app_language", "language"};
    /** A mark older than this belongs to a fill that threw before its end. */
    private static final long MARK_LIFETIME_MS = 10_000L;

    private static final ThreadLocal<Object[]> MARK = new ThreadLocal<>();

    private DramaLanguage() {}

    /** With the path of the request about to be filled. */
    public static void mark(@Nullable String path) {
        String language = isDramaPath(path) ? wanted() : null;
        if (language == null) {
            MARK.remove();
        } else {
            MARK.set(new Object[]{language, SystemClock.elapsedRealtime(), path});
        }
    }

    /** Once the request's parameters are built. */
    public static void done() {
        MARK.remove();
    }

    /** With the request's parameter map: a marked drama request asks for the picked language. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void apply(@Nullable Map params) {
        Object[] mark = MARK.get();
        if (mark == null || params == null) return;
        if (SystemClock.elapsedRealtime() - (long) mark[1] > MARK_LIFETIME_MS) {
            MARK.remove();
            return;
        }
        String language = (String) mark[0];
        List<String> changed = new ArrayList<>();
        for (String field : LANGUAGE_FIELDS) {
            Object value = params.get(field);
            if (value instanceof String && !language.equals(value)) {
                changed.add(field + "=" + value);
                params.put(field, language);
            }
        }
        if (!changed.isEmpty()) {
            Object path = mark[2];
            Logger.printDebug(() -> "Drama language: " + path + " asks for " + language
                    + " instead of " + changed + languageFields(params));
        }
    }

    /** The first language in Dub priority while Force dub is on, or null. */
    @Nullable
    static String wanted() {
        if (!Settings.FORCE_DUB.get() || Settings.FORCE_ORIGINAL_DUB.get()) return null;
        List<String> list = TrackPreference.parse(Settings.DUB_PRIORITY.get());
        if (list.isEmpty() || TrackPreference.ORIGINAL.equals(list.get(0))) return null;
        return list.get(0);
    }

    static boolean isDramaPath(@Nullable String path) {
        if (path == null) return false;
        for (String start : DRAMA_PATHS) {
            if (path.startsWith(start)) return true;
        }
        return false;
    }

    /** The request's other language-like fields, for the log. */
    @SuppressWarnings("rawtypes")
    private static String languageFields(Map params) {
        StringBuilder out = new StringBuilder();
        for (Object key : params.keySet()) {
            if (!(key instanceof String)) continue;
            String name = (String) key;
            if (name.contains("lang") || name.contains("locale")) {
                out.append(out.length() == 0 ? " (" : ", ").append(name).append('=').append(params.get(key));
            }
        }
        return out.length() == 0 ? "" : out.append(')').toString();
    }
}
