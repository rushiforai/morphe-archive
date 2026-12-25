/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.patches.LithoRelayoutPatch;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import rvx.http.okhttp3.Call;
import rvx.http.okhttp3.Callback;
import rvx.http.okhttp3.OkHttpClient;
import rvx.http.okhttp3.Request;
import rvx.http.okhttp3.Response;

/** Mixed playlists can send a Short as an ordinary video with an ordinary thumbnail and watch endpoint. */
final class PlaylistShorts implements Callback, LithoRelayoutPatch.RelayoutSpan {
    private static final Pattern VIDEO_ID = Pattern.compile("[A-Za-z0-9_-]{11}");
    // The default OkHttp client has no cookies, credentials, interceptors or disk cache.
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .callTimeout(5, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .retryOnConnectionFailure(false)
            .build();
    private static final Map<String, PlaylistShorts> cache = Utils.createSizeRestrictedMap(256);
    // Never evict an in-flight check or grow the HTTP dispatcher queue with a long playlist.
    private static final Map<String, PlaylistShorts> pending = new HashMap<>();
    private final CompletableFuture<Boolean> confirmed = new CompletableFuture<>();
    private final String id;
    private long retryAfter;

    private PlaylistShorts(String id) {
        this.id = id;
    }

    @Nullable
    static synchronized PlaylistShorts get(String id) {
        PlaylistShorts result = pending.get(id);
        return result == null ? cache.get(id) : result;
    }

    @Nullable
    static synchronized PlaylistShorts check(String id) {
        if (!VIDEO_ID.matcher(id).matches()) return null;
        PlaylistShorts result = get(id);
        if (result != null && (result.retryAfter == 0 || System.nanoTime() < result.retryAfter)) return result;
        if (pending.size() >= 32) return null;
        result = new PlaylistShorts(id);
        pending.put(id, result);
        CLIENT.newCall(new Request.Builder().url("https://www.youtube.com/shorts/" + id)
                .head().build()).enqueue(result);
        return result;
    }

    boolean isPending() {
        return !confirmed.isDone();
    }

    void onConfirmed(Runnable action) {
        confirmed.thenAccept(shortVideo -> {
            if (shortVideo) Utils.runOnMainThread(action);
        });
    }

    private void complete(int code) {
        synchronized (PlaylistShorts.class) {
            pending.remove(id);
            if (code != 200 && (code < 300 || code >= 400)) {
                retryAfter = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
            }
            cache.put(id, this);
        }
        confirmed.complete(code == 200);
        if (code == 200) LithoRelayoutPatch.relayoutOutdatedTexts();
    }

    @Override
    public boolean isOutdated() {
        return confirmed.getNow(false);
    }

    @Override
    public void onFailure(Call call, IOException error) {
        // Leave the original title intact. A later visit can retry after connectivity returns.
        Logger.printDebug(() -> "Playlist HEAD unavailable: " + error.getClass().getSimpleName());
        complete(0);
    }

    @Override
    public void onResponse(Call call, Response response) {
        try (response) {
            // Regular videos redirect to /watch. Never follow a redirect or read a response body.
            Logger.printDebug(() -> "Playlist HEAD result: " + response.code());
            complete(response.code());
        }
    }
}
