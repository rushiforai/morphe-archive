/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.assistant;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.os.Build;

import androidx.annotation.Nullable;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.common.internal.CommonComponentRegistrar;
import com.google.mlkit.common.sdkinternal.MlKitContext;
import com.google.mlkit.genai.common.DownloadCallback;
import com.google.mlkit.genai.common.FeatureStatus;
import com.google.mlkit.genai.common.GenAiException;
import com.google.mlkit.genai.prompt.Candidate;
import com.google.mlkit.genai.prompt.GenerateContentRequest;
import com.google.mlkit.genai.prompt.GenerateContentResponse;
import com.google.mlkit.genai.prompt.Generation;
import com.google.mlkit.genai.prompt.GenerativeModel;
import com.google.mlkit.genai.prompt.TextPart;
import com.google.mlkit.genai.prompt.java.GenerativeModelFutures;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;

import app.morphe.extension.assistant.AssistantCatalog.SettingEntry;
import app.morphe.extension.assistant.AssistantKeywords.BuiltInMatch;
import app.morphe.extension.assistant.AssistantKeywords.MatchResult;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

final class AssistantModel {
    static final int MAX_STEP1_PAGES = 4;
    static final int MAX_DETAIL_CHARS = 10000;
    private static final float STEADY_TEMPERATURE = 0.2f;

    @Nullable
    private static GenerativeModel generativeModel;
    @Nullable
    private static GenerativeModelFutures modelFutures;
    private static boolean mlKitInitialized;
    private static final AssistantFuture<Void> DOWNLOAD = new AssistantFuture<>();
    private static final AssistantFuture<Integer> STATUS = new AssistantFuture<>();
    private static int downloadGeneration;
    private static int lastDownloadPercent = -1;
    private static boolean modelReady;
    private static boolean modelUnavailable;
    private static boolean downloadRequired;
    private static boolean serviceDownloading;
    /**
     * The reply that is being generated, or null if there is none.
     */
    @Nullable
    private static ListenableFuture<GenerateContentResponse> pendingReply;

    interface StatusListener {
        void onReady();

        void onStatusMessage(String message);

        void onUnavailable();

        default void onDownloadRequired() {
        }

        default void onDownloadFailed() {
        }
    }

    interface TextReplyListener {
        void onReply(String replyText);

        void onError();
    }

    static final class ModelReply {
        static final ModelReply EMPTY = new ModelReply(
                Collections.emptyList(), Collections.emptyList(), Collections.emptyList());

        final List<MatchResult> exactMatches;
        final List<MatchResult> partialMatches;
        final List<BuiltInMatch> builtIns;

        ModelReply(
                List<MatchResult> exactMatches,
                List<MatchResult> partialMatches,
                List<BuiltInMatch> builtIns) {
            this.exactMatches = exactMatches;
            this.partialMatches = partialMatches;
            this.builtIns = builtIns;
        }
    }

    private AssistantModel() {
    }

    static boolean isReady() {
        return modelReady && !modelUnavailable && modelFutures != null;
    }

    static boolean isUnavailable() {
        return modelUnavailable;
    }

    static boolean isDownloadRequired() {
        return downloadRequired;
    }

    static boolean isDownloading() {
        return isDownloadRequested() || serviceDownloading;
    }

    static boolean isDownloadRequested() {
        return DOWNLOAD.isPending();
    }

    static boolean isStatusChecking() {
        return STATUS.isPending();
    }

    /** Probes the on-device API; status checks never request a download. */
    static void prepare(Context context, StatusListener listener) {
        if (!SettingsAssistant.isEnabled() || !SettingsAssistant.allowsGeminiNano()
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            listener.onUnavailable();
            return;
        }
        if (DOWNLOAD.isPending()) {
            listener.onStatusMessage(downloadStatus());
        } else if (!STATUS.isPending()) {
            checkStatus(context, listener, false);
        }
    }

    /**
     * Closes Gemini Nano, so its availability is checked again the next time it is prepared.
     */
    static void closeGemini() {
        cancelReply();
        cancelDownload();
        STATUS.cancel();
        modelReady = false;
        downloadRequired = false;
        serviceDownloading = false;
        modelUnavailable = false;
        modelFutures = null;
        GenerativeModel model = generativeModel;
        generativeModel = null;
        if (model != null) {
            try {
                model.close();
            } catch (Throwable ex) {
                Logger.printException(() -> "close failure", ex);
            }
        }
    }

    private static void ensureModel(Context context) {
        if (!mlKitInitialized) {
            MlKitContext.initializeIfNeeded(
                    context.getApplicationContext(),
                    Collections.singletonList(new CommonComponentRegistrar()));
            mlKitInitialized = true;
        }
        if (modelFutures == null) {
            generativeModel = Generation.INSTANCE.getClient();
            modelFutures = GenerativeModelFutures.from(generativeModel);
        }
    }

    private static void checkStatus(Context context, StatusListener listener, boolean afterDownload) {
        ListenableFuture<Integer> future;
        try {
            ensureModel(context);
            future = modelFutures.checkStatus();
        } catch (Exception | LinkageError ex) {
            Logger.printInfo(() -> "Gemini Nano is not available: " + ex);
            reportStatus(FeatureStatus.UNAVAILABLE, listener, afterDownload);
            return;
        }

        STATUS.observe(future, mainExecutor(context),
                status -> reportStatus(status, listener, afterDownload),
                error -> {
                    Logger.printInfo(() -> "Gemini Nano status check failed: " + error);
                    reportStatus(FeatureStatus.UNAVAILABLE, listener, afterDownload);
                });
    }

    private static void reportStatus(int status, StatusListener listener, boolean afterDownload) {
        modelReady = status == FeatureStatus.AVAILABLE;
        downloadRequired = status == FeatureStatus.DOWNLOADABLE;
        serviceDownloading = status == FeatureStatus.DOWNLOADING;
        modelUnavailable = !modelReady && !downloadRequired && !serviceDownloading;
        if (modelReady) {
            listener.onReady();
        } else if (serviceDownloading) {
            listener.onStatusMessage(downloadStatus());
        } else if (afterDownload) {
            listener.onDownloadFailed();
        } else if (downloadRequired) {
            listener.onDownloadRequired();
        } else {
            listener.onUnavailable();
        }
    }

    /** Called only by the positive action of the download confirmation dialog. */
    static void startDownload(Context context, StatusListener listener) {
        GenerativeModelFutures futures = modelFutures;
        if (futures == null || !downloadRequired || isDownloading()
                || !SettingsAssistant.isEnabled() || !SettingsAssistant.allowsGeminiNano()) {
            return;
        }
        STATUS.cancel();
        int generation = ++downloadGeneration;
        ListenableFuture<Void> future;
        try {
            future = futures.download(new DownloadCallback() {
                private long totalBytes;

                @Override
                public void onDownloadStarted(long bytesToDownload) {
                    Utils.runOnMainThread(() -> {
                        if (generation == downloadGeneration && DOWNLOAD.isPending()) {
                            totalBytes = bytesToDownload;
                            lastDownloadPercent = bytesToDownload > 0 ? 0 : -1;
                            listener.onStatusMessage(downloadStatus());
                        }
                    });
                }

                @Override
                public void onDownloadProgress(long bytesDownloaded) {
                    Utils.runOnMainThread(() -> {
                        if (generation == downloadGeneration && DOWNLOAD.isPending() && totalBytes > 0) {
                            lastDownloadPercent = (int) Math.min(100L, bytesDownloaded * 100 / totalBytes);
                            listener.onStatusMessage(downloadStatus());
                        }
                    });
                }

                @Override
                public void onDownloadCompleted() {
                    // The future owns completion. Check the installed feature status before using it.
                }

                @Override
                public void onDownloadFailed(GenAiException error) {
                    Logger.printInfo(() -> "Gemini Nano download failed", error);
                    Utils.runOnMainThread(() -> {
                        if (generation == downloadGeneration && DOWNLOAD.cancel()) {
                            reportDownloadFailure(listener);
                        }
                    });
                }
            });
        } catch (Exception | LinkageError ex) {
            Logger.printException(() -> "Gemini Nano download could not start", ex);
            listener.onDownloadFailed();
            return;
        }

        downloadRequired = false;
        DOWNLOAD.observe(future, mainExecutor(context), ignored -> {
            lastDownloadPercent = -1;
            // The SDK can resolve the future normally after emitting an error callback.
            checkStatus(context, listener, true);
        }, error -> {
            Logger.printInfo(() -> "Gemini Nano download request failed: " + error);
            reportDownloadFailure(listener);
        });
        listener.onStatusMessage(downloadStatus());
    }

    private static void reportDownloadFailure(StatusListener listener) {
        lastDownloadPercent = -1;
        downloadRequired = true;
        listener.onDownloadFailed();
    }

    /** Cancels RVX's request; AI Core may retain or continue system-managed assets. */
    static void cancelDownload() {
        if (DOWNLOAD.cancel()) {
            ++downloadGeneration;
            lastDownloadPercent = -1;
            downloadRequired = true;
        }
    }

    private static String downloadStatus() {
        return lastDownloadPercent >= 0
                ? formatDownloadProgress(lastDownloadPercent)
                : str("morphe_settings_assistant_downloading_starting");
    }

    private static String formatDownloadProgress(int percent) {
        String template = str("morphe_settings_assistant_downloading");
        if (template.isEmpty()) {
            return "";
        }
        return String.format(Locale.getDefault(), template, percent);
    }

    static void generateSteady(Context context, String prompt, TextReplyListener listener) {
        GenerateContentRequest.Builder builder =
                GenerateContentRequest.Companion.builder(new TextPart(prompt));
        builder.setTemperature(STEADY_TEMPERATURE);
        generate(context, builder, listener);
    }

    private static void generate(Context context, GenerateContentRequest.Builder builder,
                                 TextReplyListener listener) {
        GenerativeModelFutures futures = modelFutures;
        if (!isReady() || !SettingsAssistant.isEnabled() || !SettingsAssistant.allowsGeminiNano()) {
            listener.onError();
            return;
        }
        cancelReply();
        try {
            ListenableFuture<GenerateContentResponse> future =
                    futures.generateContent(builder.build());
            pendingReply = future;
            future.addListener(() -> {
                if (pendingReply != future) {
                    return;
                }
                pendingReply = null;
                String text;
                try {
                    text = extractResponseText(future.get());
                } catch (Throwable ex) {
                    Logger.printException(() -> "generateContent failure", ex);
                    listener.onError();
                    return;
                }
                listener.onReply(text);
            }, mainExecutor(context));
        } catch (Throwable ex) {
            Logger.printException(() -> "generateContent failure", ex);
            listener.onError();
        }
    }

    /**
     * Stops the reply that is being generated, if there is one. Its listener is not called.
     */
    static void cancelReply() {
        ListenableFuture<GenerateContentResponse> future = pendingReply;
        pendingReply = null;
        if (future != null) {
            future.cancel(true);
        }
    }

    static String buildRoutePrompt(
            String appName, String pageMap, String userQuery, boolean hasBuiltIns) {
        return "You route a user's request to pages of a " + appName + " app's mod settings.\n"
                + "Pages, one per line: id | page | settings on it\n" + pageMap + "\n"
                + "Request: " + userQuery + "\n"
                + "Reply with the ids of 1 to 4 pages that could hold the answer, best first, one per line. "
                + "Include pages for every part of the request.\n"
                + (hasBuiltIns
                        ? "Pick " + AssistantCatalog.BUILTIN_PAGE_ID + " only for things " + appName
                                + "'s own settings control; still list mod pages that could help.\n"
                        : "")
                + "If the request is not about using or changing a " + appName + " app at all, reply exactly: "
                + "offtopic\n"
                + "If no page fits, reply exactly: none";
    }

    static String buildDetailPrompt(
            String appName, String details, String userQuery, boolean hasBuiltIns) {
        int maxLines = hasBuiltIns ? 7 : 5;
        return "You help a user change settings of a " + appName + " app mod. Settings that may fit:\n"
                + details + "\n"
                + "Request: " + userQuery + "\n"
                + "Some requests need two settings used together (one turns a feature on, another arranges or "
                + "tunes it). List every setting that is part of the answer.\n"
                + "Only pick a setting whose 'does' text does what the request asks. A different property of the "
                + "same thing does not count.\n"
                + (hasBuiltIns
                        ? "Settings whose key starts with " + BuiltInSetting.KEY_PREFIX
                                + " are in " + appName + "'s own settings; for those, say what to pick there.\n"
                        : "")
                + "Reply with 0 to " + maxLines + " lines, best first, each exactly:\n"
                + "key | fit | what to do\n"
                + "fit is yes (the setting does what the request asks) or partly (related, but does not do it).\n"
                + "what to do (under 16 words): only say which option to pick or which steps to take, based on "
                + "that setting's own text (for example: Turn on to hide Shorts in the feed; Pick Never; Add "
                + "Search, then drag it between Home and Inbox). Never say the setting does something its text "
                + "does not say. For an on/off switch write Turn on or Turn off followed by what it does (for "
                + "example: Turn on to hide Shorts in the feed), never just Turn on or Turn off alone. Say "
                + "'Already on' if it is already set. Leave it empty when unsure.\n"
                + "If none fit, reply exactly: none";
    }

    private static String extractResponseText(GenerateContentResponse response) {
        if (response == null) {
            return "";
        }
        List<Candidate> candidates = response.getCandidates();
        if (candidates == null || candidates.isEmpty()) {
            return "";
        }
        Candidate first = candidates.get(0);
        if (first == null) {
            return "";
        }
        String text = first.getText();
        return text != null ? text : "";
    }

    static boolean isOffTopicReply(String replyText) {
        if (replyText == null) {
            return false;
        }
        String firstLine = null;
        for (String rawLine : replyText.split("\\r?\\n")) {
            String trimmed = rawLine.trim();
            if (!trimmed.isEmpty()) {
                firstLine = trimmed;
                break;
            }
        }
        if (firstLine == null) {
            return false;
        }
        int pipe = firstLine.indexOf('|');
        String markerPart = pipe >= 0 ? firstLine.substring(0, pipe) : firstLine;
        String cleanedMarker = markerPart
                .replaceFirst("^(?:\\s*(?:[-*•`\"']|\\d+[.)]))+\\s*", "")
                .replaceAll("[`*\"'\\s:]+$", "");
        return "offtopic".equalsIgnoreCase(cleanedMarker)
                || (pipe < 0 && cleanedMarker.toLowerCase(Locale.ROOT).startsWith("offtopic")
                        && (cleanedMarker.length() == 8
                                || !Character.isLetterOrDigit(cleanedMarker.charAt(8))));
    }

    static Map<String, String> parsePageTitles(String pageMap) {
        if (pageMap == null || pageMap.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> titles = new LinkedHashMap<>();
        for (String line : pageMap.split("\n")) {
            int first = line.indexOf(" | ");
            if (first <= 0) {
                continue;
            }
            int second = line.indexOf(" | ", first + 3);
            if (second <= first + 3) {
                continue;
            }
            titles.put(line.substring(0, first), line.substring(first + 3, second));
        }
        return titles;
    }

    static List<String> parsePageIds(Map<String, String> pageTitles, String replyText) {
        if (replyText == null) {
            return Collections.emptyList();
        }
        String trimmed = replyText.trim();
        String normalizedNone = trimmed.replaceAll("[\\p{Punct}\\s]+$", "");
        if (trimmed.isEmpty() || "none".equalsIgnoreCase(normalizedNone)) {
            return Collections.emptyList();
        }
        List<String> ids = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String rawLine : trimmed.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            int pipe = line.indexOf('|');
            String rawId = pipe >= 0 ? line.substring(0, pipe) : line;
            String id = cleanReplyKey(rawId);
            if (pageTitles.containsKey(id) && seen.add(id)) {
                ids.add(id);
                if (ids.size() >= MAX_STEP1_PAGES) {
                    break;
                }
            }
        }
        return ids;
    }

    static ModelReply parseModelReply(
            SettingsAssistantHost host,
            List<SettingEntry> entries,
            List<BuiltInSetting> builtIns,
            Set<String> validKeys,
            String query,
            String replyText) {
        if (replyText == null) {
            return ModelReply.EMPTY;
        }
        String trimmed = replyText.trim();
        String normalizedNone = trimmed.replaceAll("[\\p{Punct}\\s]+$", "");
        if (trimmed.isEmpty() || "none".equalsIgnoreCase(normalizedNone)) {
            return ModelReply.EMPTY;
        }
        Set<String> seen = new HashSet<>();
        List<MatchResult> exactMatches = new ArrayList<>();
        List<MatchResult> partialMatches = new ArrayList<>();
        List<BuiltInMatch> builtInMatches = new ArrayList<>();
        String[] lines = trimmed.split("\\r?\\n");
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            int pipe = line.indexOf('|');
            if (pipe <= 0) {
                continue;
            }
            String key = cleanReplyKey(line.substring(0, pipe));
            if (!validKeys.contains(key) || seen.contains(key)) {
                continue;
            }
            String rest = line.substring(pipe + 1);
            boolean exact = true;
            String rawHint;
            int secondPipe = rest.indexOf('|');
            if (secondPipe >= 0) {
                String fit = rest.substring(0, secondPipe).trim().toLowerCase(Locale.ROOT);
                rawHint = rest.substring(secondPipe + 1);
                if ("partly".equals(fit) || "partial".equals(fit)) {
                    exact = false;
                } else if (!"yes".equals(fit)) {
                    continue;
                }
            } else {
                String single = rest.trim();
                if ("partly".equalsIgnoreCase(single) || "partial".equalsIgnoreCase(single)) {
                    exact = false;
                    rawHint = "";
                } else if ("yes".equalsIgnoreCase(single)) {
                    rawHint = "";
                } else {
                    rawHint = single;
                }
            }
            String hint = exact ? cleanHint(rawHint) : null;
            if (key.startsWith(BuiltInSetting.KEY_PREFIX)) {
                if (builtInMatches.size() >= AssistantKeywords.MAX_BUILTIN_RESULTS) {
                    continue;
                }
                BuiltInSetting builtIn = AssistantCatalog.findBuiltIn(builtIns, key);
                if (builtIn == null) {
                    continue;
                }
                if (hint != null && AssistantKeywords.repeatsQueryWord(host, query, hint, builtIn)) {
                    hint = null;
                }
                seen.add(key);
                builtInMatches.add(new BuiltInMatch(builtIn, hint));
            } else {
                if (exactMatches.size() + partialMatches.size() >= AssistantKeywords.MAX_RESULTS) {
                    continue;
                }
                SettingEntry entry = AssistantCatalog.findEntry(entries, key);
                if (entry == null) {
                    continue;
                }
                if (hint != null && AssistantKeywords.repeatsQueryWord(host, query, hint, entry)) {
                    hint = null;
                    exact = false;
                }
                seen.add(key);
                if (exact) {
                    exactMatches.add(new MatchResult(entry, hint));
                } else {
                    partialMatches.add(new MatchResult(entry, null));
                }
            }
        }
        return new ModelReply(exactMatches, partialMatches, builtInMatches);
    }

    @Nullable
    static String cleanHint(@Nullable String rawHint) {
        if (rawHint == null) {
            return null;
        }
        String hint = rawHint.trim();
        if (hint.isEmpty() || "-".equals(hint)
                || "none".equalsIgnoreCase(hint) || "n/a".equalsIgnoreCase(hint)) {
            return null;
        }
        String withoutPeriod = hint.endsWith(".")
                ? hint.substring(0, hint.length() - 1).trim()
                : hint;
        if ("turn on".equalsIgnoreCase(withoutPeriod)
                || "turn off".equalsIgnoreCase(withoutPeriod)) {
            return null;
        }
        if (Character.isLowerCase(hint.charAt(0))) {
            hint = hint.substring(0, 1).toUpperCase(Locale.getDefault()) + hint.substring(1);
        }
        if (Character.isLetterOrDigit(hint.charAt(hint.length() - 1))) {
            hint = hint + '.';
        }
        return hint;
    }

    private static String cleanReplyKey(String rawKey) {
        return rawKey.replaceFirst("^(?:\\s*(?:[-*•`\\[]|\\d+[.)]))+\\s*", "")
                .replaceAll("[`\\]\\s]+$", "");
    }

    private static Executor mainExecutor(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return context.getMainExecutor();
        }
        return Utils::runOnMainThread;
    }
}
