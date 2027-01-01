/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.SocketTimeoutException;

import java.util.concurrent.Executors;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import app.mix.extension.reddit.Diagnostics;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

@SuppressWarnings("unused")
public final class InboxRequests {
    private static final String LOG_TAG = "MixInbox";
    private static final InboxRequests HANDLED = new InboxRequests();
    private static final ScheduledExecutorService TIMER = Executors.newSingleThreadScheduledExecutor();
    private static volatile OkHttpClient oauth;

    private InboxRequests() {}

    public static void setClient(OkHttpClient client) { oauth = client; }

    /** Prevents an owned call or its result from entering the Inbox request path again. */
    public static boolean isHandled(Request request) { return request.tag(InboxRequests.class) != null; }

    public static boolean isListing(Request request) { return WebFallbackRule.isInboxListing(request); }

    public static boolean showsChatItems(Request request) { return WebFallbackRule.isChatSection(request); }

    private static Request handled(Request request) {
        return request.newBuilder().tag(InboxRequests.class, HANDLED).build();
    }

    /** Null means neither request started and the normal interceptor path still owns the request. */
    public static Response tryRace(Interceptor.Chain chain) throws IOException {
        Request request = chain.request();
        OkHttpClient client = oauth;
        int timeoutMs = chain.readTimeoutMillis();
        if (client == null || timeoutMs <= 0 || WebFallbackRule.raceRule(request) != WebFallbackRule.MESSAGE_LIST) return null;
        WebSessionPreparation.Verified proof = WebSessionPreparation.ready(request);
        if (proof == null) return null;
        HttpUrl url = request.url().newBuilder().setQueryParameter("mark", "false").build();
        Request target = request.newBuilder().url(url).build();
        String cookies = proof.cookiesFor(target);
        if (cookies == null) return null;

        Request marked = handled(request);
        Call nativeCall = client.newCall(marked);
        Call webCall = directCall(WebSessionPreparation.COOKIE_CLIENT, target, cookies);
        Race race = new Race();
        long deadline = SystemClock.elapsedRealtime() + timeoutMs;
        if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "race timeoutMs=" + timeoutMs);
        enqueue(nativeCall, true, race, deadline, marked, null);
        enqueue(webCall, false, race, deadline, marked, proof);
        try {
            return race.await(chain.call(), deadline);
        } catch (InterruptedIOException stopped) {
            nativeCall.cancel();
            webCall.cancel();
            throw stopped;
        }
    }

    static Response fallback(Interceptor.Chain chain, Request request, Response original) {
        Request marked = handled(request);
        Response nativeResponse = original.newBuilder().request(marked).build();
        try {
            WebSessionPreparation.Verified proof = WebSessionPreparation.get(request, chain::proceed);
            String cookies = proof == null ? null : proof.cookiesFor(request);
            if (cookies == null) return nativeResponse;
            OkHttpClient client = WebSessionPreparation.COOKIE_CLIENT.newBuilder()
                    .callTimeout(chain.readTimeoutMillis(), TimeUnit.MILLISECONDS).build();
            Call call = directCall(client, request, cookies);
            Candidate result = listing(call.execute().newBuilder().request(marked).build());
            boolean usable = directUsable(result, proof, request);
            if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "direct fallback status=" + result.response.code()
                    + " usable=" + usable);
            if (usable) {
                Race.close(nativeResponse);
                return result.response;
            }
            Race.close(result.response);
        } catch (IOException error) {
            if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "direct fallback failed=" + error.getClass().getSimpleName());
        }
        return nativeResponse;
    }

    private static boolean directUsable(Candidate candidate, WebSessionPreparation.Verified proof, Request request) {
        if (candidate.response.code() == 401) WebSessionPreparation.invalidate(proof);
        return candidate.valid && proof.cookiesFor(request) != null;
    }

    private static Call directCall(OkHttpClient client, Request request, String cookies) {
        return client.newCall(WebSessionPreparation.cookieRequest(
                request.url().toString(), cookies, request.header("User-Agent")).header("Accept", "application/json").build());
    }

    private static void enqueue(Call call, boolean nativeSide, Race race, long deadline,
                                Request request, WebSessionPreparation.Verified proof) {
        long started = SystemClock.elapsedRealtime();
        AtomicBoolean timedOut = new AtomicBoolean();
        ScheduledFuture<?> timeout = TIMER.schedule(() -> {
            timedOut.set(true);
            call.cancel();
        }, Math.max(0, deadline - started), TimeUnit.MILLISECONDS);
        call.enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException error) {
                timeout.cancel(false);
                race.finish(nativeSide, null, timedOut.get() ? new SocketTimeoutException("Inbox leg timed out") : error, started);
            }

            @Override
            public void onResponse(Call call, Response response) {
                try {
                    Candidate candidate = listing(response.newBuilder().request(request).build());
                    if (proof != null && !directUsable(candidate, proof, request) && candidate.valid) {
                        Race.close(candidate.response);
                        candidate = null;
                    }
                    race.finish(nativeSide, candidate, null, started);
                } catch (IOException | RuntimeException error) {
                    race.finish(nativeSide, null, timedOut.get() ? new SocketTimeoutException("Inbox leg timed out") : error, started);
                } finally {
                    timeout.cancel(false);
                }
            }
        });
    }

    private static Candidate listing(Response response) throws IOException {
        if (response == null) return null;
        if (response.code() != 200 || response.body() == null) return new Candidate(response, false);
        try (Response original = response) {
            MediaType type = original.body().contentType();
            String raw = original.body().string();
            boolean valid;
            try {
                JSONObject listing = new JSONObject(raw);
                JSONObject data = listing.optJSONObject("data");
                valid = "Listing".equals(listing.optString("kind"))
                        && data != null && data.optJSONArray("children") != null;
            } catch (JSONException unreadable) {
                valid = false;
            }
            return new Candidate(original.newBuilder().body(ResponseBody.create(raw, type)).build(), valid);
        }
    }

    private static final class Candidate {
        final Response response;
        final boolean valid;

        Candidate(Response response, boolean valid) { this.response = response; this.valid = valid; }
    }

    private static final class Race {
        private Response winner;
        private Response nativeFailure;
        private Throwable nativeError;
        private boolean nativeDone;
        private boolean webDone;
        private boolean returned;

        synchronized void finish(boolean nativeSide, Candidate candidate, Throwable error, long start) {
            String side = nativeSide ? "oauth" : "web";
            if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "race side=" + side
                    + " status=" + (candidate == null ? -1 : candidate.response.code())
                    + " outcome=" + (candidate != null && candidate.valid ? "listing"
                            : error instanceof SocketTimeoutException ? "timeout" : "unusable")
                    + " ms=" + (SystemClock.elapsedRealtime() - start));
            if (nativeSide) {
                nativeDone = true;
                nativeError = error;
            } else webDone = true;
            if (candidate != null) {
                if (!returned && winner == null && candidate.valid) {
                    winner = candidate.response;
                    if (Diagnostics.tracing()) Diagnostics.trace(LOG_TAG, "race winner=" + side);
                } else if (!returned && winner == null && nativeSide) nativeFailure = candidate.response;
                else close(candidate.response);
            }
            notifyAll();
        }

        synchronized Response await(Call parent, long deadline) throws IOException {
            try {
                while (winner == null && !(nativeDone && webDone)) {
                    if (parent.isCanceled()) throw new InterruptedIOException("Inbox request canceled");
                    long remaining = deadline - SystemClock.elapsedRealtime();
                    if (remaining <= 0) break;
                    wait(Math.min(remaining, 100L));
                }
                if (parent.isCanceled()) throw new InterruptedIOException("Inbox request canceled");
                Response result = winner != null ? winner : nativeFailure;
                if (result == null) {
                    if (nativeError instanceof IOException) throw (IOException) nativeError;
                    if (nativeError != null) throw new IOException("Inbox OAuth failed", nativeError);
                    throw new SocketTimeoutException("Inbox listing timed out");
                }
                if (result == winner) winner = null;
                else nativeFailure = null;
                return result;
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new InterruptedIOException("Inbox request interrupted");
            } finally {
                returned = true;
                close(winner);
                close(nativeFailure);
                winner = null;
                nativeFailure = null;
            }
        }

        private static void close(Response response) {
            if (response != null && response.body() != null) response.close();
        }
    }
}
