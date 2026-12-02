/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 *
 * Part of the Twitter Bookmarker overlay: see morphe/README.md.
 */

package app.morphe.extension.twitter.patches.bookmarker;

import android.content.Context;
import android.content.SharedPreferences;

import app.morphe.extension.shared.Utils;

/**
 * Where the phone keeps the backend address, the token, and the last collection
 * list it saw.
 *
 * <p>These live in the overlay's own preference file rather than in Piko's
 * {@code piko_settings}. Piko's rows are built in Java inside its
 * {@code ScreenBuilder}, so a row there would mean shipping a modified copy of a
 * 1400-line upstream file and re-checking it on every pin bump; a file of our own
 * keeps the overlay additive and keeps these two values independently
 * resettable. The settings dialog in this package is their editor.
 */
public final class BookmarkerPrefs {

    private static final String FILE_NAME = "twb_settings";
    private static final String KEY_BACKEND_URL = "backend_url";

    /**
     * Where the backend is when the user has not typed an address yet.
     *
     * <p>The archive is served over a Cloudflare tunnel with a stable hostname, so
     * the public HTTPS address is a constant of this deployment rather than
     * something each install has to discover. It is only a fallback: an address
     * the user saved always wins, and a LAN or loopback address still works when
     * typed in.
     */
    public static final String DEFAULT_BACKEND_URL = "https://tw-bookmark-e41fc2b5.alyza.my.id";

    /**
     * The address this deployment used to answer on, kept only to recognise it.
     *
     * <p>The domain moved: {@code nadif.dev} no longer delegates to Cloudflare, so
     * that hostname resolves to a parking page whose TLS edge rejects the name with
     * alert 112 ({@code TLSV1_ALERT_UNRECOGNIZED_NAME}). An install that saved the
     * old address before the move would otherwise keep failing with an error that
     * says nothing about the real cause.
     */
    private static final String LEGACY_HOST = "tw-bookmark-e41fc2b5.nadif.dev";

    private static final String KEY_BACKEND_TOKEN = "backend_token";
    private static final String KEY_COLLECTIONS_JSON = "collections_json";
    private static final String KEY_COLLECTIONS_AT = "collections_at";
    private static final String KEY_COLLECTIONS_URL = "collections_url";

    private BookmarkerPrefs() {}

    private static SharedPreferences prefs() {
        return Utils.getContext().getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    /** The address as the user typed it, normalized, or "" when unset. */
    public static String backendUrl() {
        String saved = BookmarkerApi.normalizeBaseUrl(prefs().getString(KEY_BACKEND_URL, ""));
        // A saved address on the hostname this deployment has left behind cannot
        // work, and the failure it produces (alert 112 from the parking edge) does
        // not name the real cause. Migrating it here means every caller — the save
        // flow, the cache, the gallery — stops asking the dead host for anything,
        // without the user having to find the settings dialog first.
        if (saved.contains(LEGACY_HOST)) {
            String migrated = BookmarkerApi.normalizeBaseUrl(
                    saved.replace(LEGACY_HOST, hostOf(DEFAULT_BACKEND_URL)));
            prefs().edit().putString(KEY_BACKEND_URL, migrated).apply();
            return migrated;
        }
        return saved;
    }

    /** The host[:port] of an absolute URL; "" when it has none. */
    private static String hostOf(String url) {
        int scheme = url.indexOf("://");
        return scheme < 0 ? "" : url.substring(scheme + 3);
    }

    /**
     * What the settings field starts out holding: the saved address, or
     * {@link #DEFAULT_BACKEND_URL} when nothing has been saved yet.
     *
     * <p>Only the editor uses this. {@link #backendUrl()} stays empty until the
     * user actually saves, so {@link #isConfigured()} still means "someone chose
     * an address" and the first tap still opens the dialog — which now needs only
     * the token typed into it.
     */
    public static String backendUrlOrDefault() {
        String saved = backendUrl();
        return saved.isEmpty() ? DEFAULT_BACKEND_URL : saved;
    }

    /** The bearer token, or "" — which means "send no Authorization header". */
    public static String backendToken() {
        String token = prefs().getString(KEY_BACKEND_TOKEN, "");
        return token == null ? "" : token.trim();
    }

    /**
     * True once there is an address to talk to. A token is deliberately not part
     * of this: a backend reached over loopback or through a tunnel on this
     * machine needs none, and demanding one would block a setup that works.
     */
    public static boolean isConfigured() {
        return !backendUrl().isEmpty();
    }

    /**
     * The collection list from the last successful fetch, as JSON, or "".
     *
     * <p>Kept so the picker can be drawn from disk on a cold app start instead of
     * waiting for a request; {@link #cachedCollectionsAt()} is its age, and the
     * cache refreshes once it is older than its TTL. It is only usable for the
     * backend that wrote it — see {@link #cachedCollectionsUrl()}.
     */
    public static String cachedCollectionsJson() {
        String json = prefs().getString(KEY_COLLECTIONS_JSON, "");
        return json == null ? "" : json;
    }

    /** When {@link #cachedCollectionsJson()} was written, or 0 if never. */
    public static long cachedCollectionsAt() {
        return prefs().getLong(KEY_COLLECTIONS_AT, 0L);
    }

    /**
     * The backend the cached list came from.
     *
     * <p>Stored because a collection is identified by its slug, and slugs are only
     * meaningful inside one archive: offering the previous backend's slugs as save
     * targets would quietly create those collections in the new one.
     */
    public static String cachedCollectionsUrl() {
        String url = prefs().getString(KEY_COLLECTIONS_URL, "");
        return url == null ? "" : url;
    }

    public static void saveCachedCollections(String json, String backendUrl) {
        prefs().edit()
                .putString(KEY_COLLECTIONS_JSON, json == null ? "" : json)
                .putString(KEY_COLLECTIONS_URL, backendUrl == null ? "" : backendUrl)
                .putLong(KEY_COLLECTIONS_AT, System.currentTimeMillis())
                .apply();
    }

    public static void save(String backendUrl, String token) {
        prefs().edit()
                .putString(KEY_BACKEND_URL, BookmarkerApi.normalizeBaseUrl(backendUrl))
                .putString(KEY_BACKEND_TOKEN, token == null ? "" : token.trim())
                .apply();
    }
}
