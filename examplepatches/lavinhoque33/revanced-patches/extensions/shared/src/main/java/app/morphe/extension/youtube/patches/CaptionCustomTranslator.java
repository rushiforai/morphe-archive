/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.voiceovertranslation.OpenAiChatClient;

/**
 * Translates caption blocks with the custom OpenAI-compatible provider that is set up for the
 * voice over translation. One chat request per batch of blocks. Blocking: call it on a worker thread.
 * Scheduling, retries and caching of ready cues belong to the {@link CaptionSession}.
 */
final class CaptionCustomTranslator implements CaptionSession.Translator {
    static final CaptionCustomTranslator INSTANCE = new CaptionCustomTranslator();

    // The whole generation is read before the answer arrives, and a self-hosted model can be slow.
    private static final int READ_TIMEOUT_MS = 20_000;
    private static final int CACHE_CAPACITY = 256;
    // A cue that keeps failing must not show a toast per retry.
    private static final long REPORT_INTERVAL_MS = 30_000;
    // Long server text would fill the screen as a toast.
    private static final int REPORT_DETAIL_MAX_CHARS = 150;

    private final Map<String, String> cache = new LinkedHashMap<>(CACHE_CAPACITY, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> entry) {
            return size() > CACHE_CAPACITY;
        }
    };
    private final Map<HttpURLConnection, BooleanSupplier> pendingConnections = new IdentityHashMap<>();
    private String lastReport = "";
    private long lastReportMs = Long.MIN_VALUE;

    CaptionCustomTranslator() {
    }

    /** @return true when the custom provider has a usable base URL and model name. */
    static boolean isConfigured() {
        return OpenAiChatClient.customConfigProblem() == null;
    }

    /** Disconnects pending requests whose sessions are no longer active. Call on a worker thread. */
    void cancelInactive() {
        List<HttpURLConnection> inactive = new ArrayList<>();
        synchronized (pendingConnections) {
            for (Map.Entry<HttpURLConnection, BooleanSupplier> entry : pendingConnections.entrySet()) {
                if (!entry.getValue().getAsBoolean()) inactive.add(entry.getKey());
            }
        }
        for (HttpURLConnection connection : inactive) connection.disconnect();
    }

    @Override
    public List<String> translate(String source, String target, List<String> texts) throws IOException {
        return translate(source, target, texts, () -> true);
    }

    @Override
    @Nullable
    public String cached(String source, String target, String text) {
        synchronized (cache) {
            return cache.get(key(source, target, text));
        }
    }

    @Override
    public List<String> translate(String source, String target, List<String> texts, BooleanSupplier active)
            throws IOException {
        if (texts == null || texts.isEmpty() || texts.size() > CaptionBlockTranslator.MAX_BATCH_TEXTS) {
            throw new IOException("Caption batch must contain 1.." + CaptionBlockTranslator.MAX_BATCH_TEXTS
                    + " texts");
        }
        if (source.equalsIgnoreCase(target)) return Collections.unmodifiableList(new ArrayList<>(texts));

        List<String> result = new ArrayList<>(texts.size());
        List<String> missing = new ArrayList<>();
        for (String text : texts) {
            String value = cached(source, target, text);
            result.add(value);
            if (value == null) missing.add(text);
        }
        if (missing.isEmpty()) return Collections.unmodifiableList(result);

        List<String> translated = requestTranslation(target, missing, active);
        boolean available = false;
        int next = 0;
        synchronized (cache) {
            for (int i = 0; i < result.size(); i++) {
                if (result.get(i) != null) continue;

                String value = translated.get(next++);
                result.set(i, value);
                if (value == null) continue;

                available = true;
                cache.put(key(source, target, texts.get(i)), value);
            }
        }
        if (!available) {
            // The model answered without usable lines. Asking again can give a usable answer.
            throw new CaptionBlockTranslator.Failure("No valid caption translation", 0, true);
        }
        return Collections.unmodifiableList(result);
    }

    private List<String> requestTranslation(String target, List<String> texts, BooleanSupplier active)
            throws IOException {
        checkActive(active);
        String problem = OpenAiChatClient.customConfigProblem();
        if (problem != null) {
            report(str(problem));
            throw new CaptionBlockTranslator.Failure("Custom caption provider is not configured", 0, false);
        }

        List<String> lines = new ArrayList<>(texts.size());
        // A line break would be read as the start of the next numbered line.
        for (String text : texts) lines.add(text.replace('\n', ' '));

        HttpURLConnection[] connection = new HttpURLConnection[1];
        try {
            List<String> translated = OpenAiChatClient.translateLines(lines, target, READ_TIMEOUT_MS, opened -> {
                connection[0] = opened;
                synchronized (pendingConnections) {
                    pendingConnections.put(opened, active);
                }
            });
            checkActive(active);
            return translated;
        } catch (OpenAiChatClient.ChatException failure) {
            // A request cut because its session ended is not a failure of the provider.
            checkActive(active);
            report(describe(failure));
            throw new CaptionBlockTranslator.Failure("Custom caption provider failed: " + failure.getMessage(),
                    failure.retryAfterMs, failure.isRetryable());
        } finally {
            if (connection[0] != null) {
                synchronized (pendingConnections) {
                    pendingConnections.remove(connection[0]);
                }
            }
        }
    }

    private static String describe(OpenAiChatClient.ChatException failure) {
        String detail = failure.detail.length() > REPORT_DETAIL_MAX_CHARS
                ? failure.detail.substring(0, REPORT_DETAIL_MAX_CHARS) + "…" : failure.detail;
        if (failure.httpStatus == 0) return str("morphe_vot_provider_failure", "Custom", detail);

        String message = str("morphe_vot_custom_error", failure.httpStatus);
        return detail.isEmpty() ? message : message + ": " + detail;
    }

    /** @return true when a failure was shown as a toast with its reason during the last report interval. */
    synchronized boolean announcedFailure() {
        return !lastReport.isEmpty() && System.nanoTime() / 1_000_000L - lastReportMs < REPORT_INTERVAL_MS;
    }

    /** Shows why captions are not translated, once for the same reason within {@link #REPORT_INTERVAL_MS}. */
    private void report(String message) {
        final long now = System.nanoTime() / 1_000_000L;
        synchronized (this) {
            if (message.equals(lastReport) && now - lastReportMs < REPORT_INTERVAL_MS) return;

            lastReport = message;
            lastReportMs = now;
        }
        Logger.printInfo(() -> "Custom caption provider: " + message);
        Utils.showToastLong(message);
    }

    private static void checkActive(BooleanSupplier active) {
        if (!active.getAsBoolean()) throw new CancellationException("Caption session is no longer active");
    }

    private static String key(String source, String target, String text) {
        return source.toLowerCase(Locale.ROOT) + '\n' + target.toLowerCase(Locale.ROOT) + '\n' + text;
    }
}
