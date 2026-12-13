package com.leverageinventions.gboardtweaks.extension;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.lang.ref.WeakReference;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Native asynchronous Gemini API client for KeyShortcut AI actions.
 */
public final class GeminiHelper {

    /*************************************************************************
     * CONFIGURATION & STORAGE KEYS
     *************************************************************************/

    private static final String STATE_PREFS_NAME = "gboard_tweaks_gemini_state";
    private static final String KEY_LAST_ERROR = "g_last_error";
    private static final String KEY_PENDING = "g_pending";
    private static final String KEY_SKIP_PREFIX = "g_skip_";
    private static final String KEY_LAST_429_PREFIX = "g_l429_";

    private static final String ENDPOINT_BASE =
            "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String ENDPOINT_SUFFIX = ":generateContent";

    private static final long COOLDOWN_429_MS = 65_000L;
    private static final long COOLDOWN_503_MS = 300_000L;
    private static final long REPEAT_429_WINDOW_MS = 300_000L;
    private static final long FALLBACK_CUTOFF_MS = 10_000L;
    private static final long TOTAL_BUDGET_MS = 14_000L;
    private static final long FALLBACK_MIDNIGHT_OFFSET_MS = 43_200_000L;

    private static final int CONNECT_TIMEOUT_MS = 4_000;
    private static final int READ_TIMEOUT_MS = 9_000;
    private static final int MIN_FALLBACK_READ_TIMEOUT_MS = 3_000;
    private static final int MAX_OUTPUT_TOKENS = 4096;
    private static final int MAX_CLIPBOARD_CHARS = 4000;
    private static final int MAX_ERROR_LOG_CHARS = 4000;
    private static final int MAX_TOAST_CHARS = 100;
    private static final int FALLBACK_SURROUNDING_CHARS = 20_000;
    private static final long OVERLAY_TOAST_DURATION_MS = 2_000L;
    private static final int OVERLAY_TOAST_BOTTOM_MARGIN_DP = 24;
    private static final int OVERLAY_TOAST_BG_COLOR = 0xDD222222;

    private static final double TEMPERATURE_ACTION_1 = 0.4;
    private static final double TEMPERATURE_ACTION_2 = 0.5;

    private static final String[] SAFETY_CATEGORIES = {
        "HARM_CATEGORY_HARASSMENT",
        "HARM_CATEGORY_HATE_SPEECH",
        "HARM_CATEGORY_SEXUALLY_EXPLICIT",
        "HARM_CATEGORY_DANGEROUS_CONTENT"
    };

    private static final ModelSpec[] MODELS = {
        new ModelSpec("gemini-3-flash-preview", "3-flash", true, true),
        new ModelSpec("gemini-3.6-flash", "3.6", true, true),
        new ModelSpec("gemini-flash-lite-latest", "lite", false, false)
    };

    private static final Pattern DAILY_QUOTA_PATTERN =
            Pattern.compile("per\\s*day|daily|rpd", Pattern.CASE_INSENSITIVE);
    private static final Pattern LINE_ENDING_PATTERN =
            Pattern.compile("\\r\\n?");
    private static final Pattern ACTION1_DASH_SEP_PATTERN =
            Pattern.compile("^([\\s\\S]+)\\n[ \\t]*---[ \\t]*\\n([\\s\\S]+)$");
    // Requires exactly 3 empty lines (4 consecutive newlines with no whitespace on empty lines).
    private static final Pattern ACTION1_BLANK_LINE_SEP_PATTERN =
            Pattern.compile("^([\\s\\S]+)\\n{4,}([^\\n]+)$");
    private static final Pattern TRAILING_PERIOD_PATTERN =
            Pattern.compile("(?<!\\.)\\.$");

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static Toast activeSystemToast = null;
    private static WeakReference<TextView> activeOverlayView = null;
    private static Runnable activeOverlayRemoval = null;
    private static final AtomicBoolean IN_FLIGHT = new AtomicBoolean(false);
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(
            new ThreadFactory() {
                @Override
                public Thread newThread(Runnable runnable) {
                    Thread thread = new Thread(runnable, "GboardTweaksGemini");
                    thread.setDaemon(true);
                    return thread;
                }
            });

    private GeminiHelper() {
    }

    /*************************************************************************
     * PUBLIC KEYSHORTCUT ACTIONS
     *************************************************************************/

    /**
     * Action 1 (G): Edits or generates text from the active input field (selection or full field).
     */
    public static boolean performAction1(final Context context, final InputConnection connection) {
        if (context == null || connection == null) {
            return false;
        }
        final Context app = getAppContext(context);
        CustomSettingsHelper.ensureInitialized(app);

        final InputSnapshot snapshot = captureInputSnapshot(connection);
        final String cleanText = normalizeLineEndings(snapshot.text).trim();
        if (cleanText.isEmpty()) {
            return true;
        }

        final String apiKey = CustomSettingsHelper.getGeminiApiKey();
        if (apiKey.isEmpty()) {
            showToast(context, "Error: Missing API Key");
            logError(app, "Error: Missing GEMINI_API_KEY");
            return true;
        }

        if (!IN_FLIGHT.compareAndSet(false, true)) {
            showToast(context, "Gemini is already running...");
            return true;
        }

        final String systemInstruction = CustomSettingsHelper.getGeminiAction1Prompt();
        final String userContent = buildAction1UserContent(cleanText);

        final WeakReference<Context> uiContextRef = new WeakReference<Context>(context);
        showToast(context, "Gemini...");
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final GeminiResult result = callGemini(
                            "Action 1",
                            uiContextRef,
                            app,
                            apiKey,
                            userContent,
                            systemInstruction,
                            TEMPERATURE_ACTION_1,
                            MAX_OUTPUT_TOKENS);
                    if (result.ok && result.text != null && !result.text.isEmpty()) {
                        deliverResultToEditor(uiContextRef, app, connection, snapshot, result.text);
                    }
                } catch (Throwable err) {
                    String msg = formatThrowable(err);
                    showToast(resolveToastContext(uiContextRef, app),
                            "Fatal: " + truncate(msg, MAX_TOAST_CHARS));
                    logError(app, "[GeminiAction1] Fatal: " + msg);
                } finally {
                    IN_FLIGHT.set(false);
                }
            }
        });
        return true;
    }

    /**
     * Action 2 (Q): Generates a direct reply from clipboard text, using any input text as a hint.
     */
    public static boolean performAction2(final Context context, final InputConnection connection) {
        if (context == null || connection == null) {
            return false;
        }
        final Context app = getAppContext(context);
        CustomSettingsHelper.ensureInitialized(app);

        String rawClip = readClipboardText(app);
        String clipText = normalizeLineEndings(rawClip).trim();
        if (clipText.isEmpty()) {
            showToast(context, "Clipboard is empty");
            return true;
        }
        if (clipText.length() > MAX_CLIPBOARD_CHARS) {
            clipText = clipText.substring(clipText.length() - MAX_CLIPBOARD_CHARS);
        }

        final String apiKey = CustomSettingsHelper.getGeminiApiKey();
        if (apiKey.isEmpty()) {
            showToast(context, "Error: Missing API Key");
            logError(app, "Error: Missing GEMINI_API_KEY");
            return true;
        }

        if (!IN_FLIGHT.compareAndSet(false, true)) {
            showToast(context, "Gemini is already running...");
            return true;
        }

        final InputSnapshot snapshot = captureInputSnapshot(connection);
        final String hint = normalizeLineEndings(snapshot.text).trim();
        final String systemInstruction = CustomSettingsHelper.getGeminiAction2Prompt();
        final String userContent = hint.isEmpty()
                ? "Received messages:\n" + clipText
                : "Received messages:\n" + clipText
                        + "\n\nAdditional instruction for my reply:\n" + hint;

        final WeakReference<Context> uiContextRef = new WeakReference<Context>(context);
        showToast(context, "Gemini...");
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final GeminiResult result = callGemini(
                            "Action 2",
                            uiContextRef,
                            app,
                            apiKey,
                            userContent,
                            systemInstruction,
                            TEMPERATURE_ACTION_2,
                            MAX_OUTPUT_TOKENS);
                    if (result.ok && result.text != null && !result.text.isEmpty()) {
                        deliverResultToEditor(uiContextRef, app, connection, snapshot, result.text);
                    }
                } catch (Throwable err) {
                    String msg = formatThrowable(err);
                    showToast(resolveToastContext(uiContextRef, app),
                            "Fatal: " + truncate(msg, MAX_TOAST_CHARS));
                    logError(app, "[GeminiAction2] Fatal: " + msg);
                } finally {
                    IN_FLIGHT.set(false);
                }
            }
        });
        return true;
    }


    /*************************************************************************
     * ACTION 1 PROMPT PARSING
     *************************************************************************/

    private static String buildAction1UserContent(String cleanText) {
        String originalText = "";
        String customInstruction;

        Matcher dashMatcher = ACTION1_DASH_SEP_PATTERN.matcher(cleanText);
        if (dashMatcher.matches()) {
            originalText = dashMatcher.group(1).trim();
            customInstruction = dashMatcher.group(2).trim();
        } else {
            Matcher blankLineMatcher = ACTION1_BLANK_LINE_SEP_PATTERN.matcher(cleanText);
            if (blankLineMatcher.matches()) {
                originalText = blankLineMatcher.group(1).trim();
                customInstruction = blankLineMatcher.group(2).trim();
            } else {
                customInstruction = cleanText;
            }
        }

        if (!originalText.isEmpty()) {
            return "Source text:\n" + originalText
                    + "\n\nInstruction to apply:\n" + customInstruction;
        }
        return customInstruction;
    }

    /*************************************************************************
     * SHARED GEMINI API ENGINE (FALLBACK CHAIN + COOLDOWNS)
     *************************************************************************/

    /**
     * Returns the latest Gemini status/error log stored on this device.
     */
    public static String getLastLog(Context context) {
        if (context == null) {
            return "";
        }
        return getStateString(getStatePrefs(getAppContext(context)), KEY_LAST_ERROR);
    }

    /**
     * Clears the stored Gemini status/error log.
     */
    public static void clearLastLog(Context context) {
        if (context == null) {
            return;
        }
        removeStateKey(getStatePrefs(getAppContext(context)), KEY_LAST_ERROR);
    }

    private static GeminiResult callGemini(
            String actionLabel,
            WeakReference<Context> uiContextRef,
            Context app,
            String apiKey,
            String userContent,
            String systemInstruction,
            double temperature,
            int maxOutputTokens) {
        long startTime = System.currentTimeMillis();
        SharedPreferences statePrefs = getStatePrefs(app);
        List<String> notes = new ArrayList<String>();
        List<String> errorDetails = new ArrayList<String>();

        // If a previous tracked request died mid-flight, cool that model down for 5 minutes.
        String pendingRaw = getStateString(statePrefs, KEY_PENDING);
        if (!pendingRaw.isEmpty()) {
            removeStateKey(statePrefs, KEY_PENDING);
            int sep = pendingRaw.indexOf('|');
            if (sep > 0) {
                String pendingModel = pendingRaw.substring(0, sep);
                long pendingTime = parseLongSafe(pendingRaw.substring(sep + 1));
                if (!pendingModel.isEmpty() && pendingTime + COOLDOWN_503_MS > startTime) {
                    setStateLong(statePrefs, KEY_SKIP_PREFIX + pendingModel, pendingTime + COOLDOWN_503_MS);
                }
            }
        }

        // Filter out models currently in cooldown.
        List<ModelSpec> activeModels = new ArrayList<ModelSpec>(MODELS.length);
        for (ModelSpec spec : MODELS) {
            if (spec.trackCooldown) {
                String skipKey = KEY_SKIP_PREFIX + spec.id;
                long skipUntil = getStateLong(statePrefs, skipKey);
                if (skipUntil > startTime) {
                    notes.add(spec.label + ":skip");
                    continue;
                } else if (skipUntil > 0L) {
                    removeStateKey(statePrefs, skipKey);
                }
            }
            activeModels.add(spec);
        }

        String lastError = "";
        for (int i = 0; i < activeModels.size(); i++) {
            if (i > 0 && System.currentTimeMillis() - startTime > FALLBACK_CUTOFF_MS) {
                notes.add("timeout");
                lastError = "Timeout before trying " + activeModels.get(i).id + " (" + lastError + ")";
                errorDetails.add(lastError);
                break;
            }

            ModelSpec spec = activeModels.get(i);
            String model = spec.id;
            String shortName = spec.label;

            try {
                if (spec.trackCooldown) {
                    setStateString(statePrefs, KEY_PENDING, model + "|" + System.currentTimeMillis());
                }

                int readTimeoutMs = computeReadTimeoutMs(startTime);
                HttpResponse response = executeGenerateContent(
                        model, apiKey, userContent, systemInstruction,
                        temperature, maxOutputTokens, spec.useThinkingLow, readTimeoutMs);

                if (response.status == 400
                        && spec.useThinkingLow
                        && (response.body == null || !response.body.contains("API key"))
                        && System.currentTimeMillis() - startTime < FALLBACK_CUTOFF_MS) {
                    int retryTimeoutMs = computeReadTimeoutMs(startTime);
                    response = executeGenerateContent(
                            model, apiKey, userContent, systemInstruction,
                            temperature, maxOutputTokens, false, retryTimeoutMs);
                }

                if (spec.trackCooldown) {
                    removeStateKey(statePrefs, KEY_PENDING);
                }

                JSONObject data;
                try {
                    data = new JSONObject(response.body != null ? response.body : "");
                } catch (Throwable parseErr) {
                    notes.add(shortName + ":" + response.status);
                    lastError = "[" + model + "] HTTP " + response.status + ": " + response.body;
                    errorDetails.add(lastError);
                    if (spec.trackCooldown) {
                        applyGeminiCooldown(statePrefs, model, response.status, response.body);
                    }
                    continue;
                }

                if (response.isOk()) {
                    JSONArray candidates = data.optJSONArray("candidates");
                    if (candidates != null && candidates.length() > 0) {
                        JSONObject candidate = candidates.optJSONObject(0);
                        if (candidate != null) {
                            String finishReason = candidate.optString("finishReason", "");
                            if (!finishReason.isEmpty() && !"STOP".equals(finishReason)) {
                                notes.add(shortName + ":" + finishReason);
                                lastError = "[" + model + "] Stopped (" + finishReason + ")";
                                errorDetails.add(lastError);
                                continue;
                            }
                            String outputText = extractCandidateText(candidate);
                            if (!outputText.isEmpty()) {
                                if (spec.trackCooldown) {
                                    removeStateKey(statePrefs, KEY_LAST_429_PREFIX + model);
                                }
                                String usedModel = data.optString("modelVersion", "");
                                if (usedModel.isEmpty()) {
                                    usedModel = model;
                                }
                                String toastMsg = notes.isEmpty()
                                        ? usedModel
                                        : usedModel + " (" + joinList(notes, ", ") + ")";
                                showToast(resolveToastContext(uiContextRef, app), toastMsg);
                                String durationSec = formatDurationSec(System.currentTimeMillis() - startTime);
                                String header = "[" + actionLabel + " | " + durationSec + "] " + toastMsg;
                                logError(app, errorDetails.isEmpty()
                                        ? header
                                        : header + "\n" + joinList(errorDetails, "\n"));
                                return GeminiResult.success(outputText);
                            }
                        }
                    }
                }

                notes.add(shortName + ":" + response.status);
                JSONObject promptFeedback = data.optJSONObject("promptFeedback");
                String blockReason = promptFeedback != null
                        ? promptFeedback.optString("blockReason", "")
                        : "";
                JSONObject errObj = data.optJSONObject("error");
                String errMsg = errObj != null ? errObj.optString("message", "") : "";
                if (errMsg.isEmpty()) {
                    errMsg = !blockReason.isEmpty()
                            ? "Blocked (" + blockReason + ")"
                            : "No candidates (HTTP " + response.status + ")";
                }

                lastError = "[" + model + "] HTTP " + response.status + ": " + errMsg;
                errorDetails.add(lastError);
                if (spec.trackCooldown) {
                    applyGeminiCooldown(statePrefs, model, response.status, errMsg);
                }
                if (response.status == 401
                        || (response.status == 400 && errMsg.contains("API key"))) {
                    break;
                }
            } catch (Throwable err) {
                if (spec.trackCooldown) {
                    removeStateKey(statePrefs, KEY_PENDING);
                }
                notes.add(shortName + ":err");
                lastError = "[" + model + "] " + formatThrowable(err);
                errorDetails.add(lastError);
            }
        }

        String failSummary = notes.isEmpty()
                ? "Error: "
                : "Error (" + joinList(notes, ", ") + "): ";
        String failMsg = failSummary + (lastError.isEmpty() ? "No response" : lastError);
        showToast(resolveToastContext(uiContextRef, app), truncate(failMsg, MAX_TOAST_CHARS));
        String durationSec = formatDurationSec(System.currentTimeMillis() - startTime);
        String failHeader = "[" + actionLabel + " | " + durationSec + "] ";
        logError(app, errorDetails.isEmpty()
                ? failHeader + failMsg
                : failHeader + failSummary + "\n" + joinList(errorDetails, "\n"));
        return GeminiResult.failure();
    }

    private static int computeReadTimeoutMs(long startTime) {
        long remaining = TOTAL_BUDGET_MS - (System.currentTimeMillis() - startTime);
        if (remaining >= READ_TIMEOUT_MS) {
            return READ_TIMEOUT_MS;
        }
        return (int) Math.max(MIN_FALLBACK_READ_TIMEOUT_MS, remaining);
    }

    private static String formatDurationSec(long elapsedMs) {
        long clamped = Math.max(0L, elapsedMs);
        return String.format(Locale.US, "%.1fs", clamped / 1000.0);
    }

    private static HttpResponse executeGenerateContent(
            String model,
            String apiKey,
            String userContent,
            String systemInstruction,
            double temperature,
            int maxOutputTokens,
            boolean useThinkingLow,
            int readTimeoutMs) throws Exception {
        JSONObject payload = new JSONObject();

        JSONArray contents = new JSONArray();
        JSONObject userMessage = new JSONObject();
        JSONArray userParts = new JSONArray();
        userParts.put(new JSONObject().put("text", userContent));
        userMessage.put("parts", userParts);
        contents.put(userMessage);
        payload.put("contents", contents);

        if (systemInstruction != null && !systemInstruction.isEmpty()) {
            JSONObject sysInstruction = new JSONObject();
            JSONArray sysParts = new JSONArray();
            sysParts.put(new JSONObject().put("text", systemInstruction));
            sysInstruction.put("parts", sysParts);
            payload.put("systemInstruction", sysInstruction);
        }

        JSONArray safetySettings = new JSONArray();
        for (String category : SAFETY_CATEGORIES) {
            safetySettings.put(new JSONObject()
                    .put("category", category)
                    .put("threshold", "BLOCK_NONE"));
        }
        payload.put("safetySettings", safetySettings);

        JSONObject generationConfig = new JSONObject();
        generationConfig.put("temperature", temperature);
        generationConfig.put("maxOutputTokens", maxOutputTokens);
        if (useThinkingLow) {
            generationConfig.put("thinkingConfig", new JSONObject().put("thinkingLevel", "LOW"));
        }
        payload.put("generationConfig", generationConfig);

        byte[] requestBytes = payload.toString().getBytes(StandardCharsets.UTF_8);
        HttpURLConnection conn = null;
        try {
            URL url = new URL(ENDPOINT_BASE + model + ENDPOINT_SUFFIX);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(readTimeoutMs);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("x-goog-api-key", apiKey);

            OutputStream output = conn.getOutputStream();
            try {
                output.write(requestBytes);
                output.flush();
            } finally {
                output.close();
            }

            int status = conn.getResponseCode();
            InputStream stream = (status >= 200 && status < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();
            String body = readStreamUtf8(stream);
            return new HttpResponse(status, body);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String extractCandidateText(JSONObject candidate) {
        JSONObject content = candidate.optJSONObject("content");
        if (content == null) {
            return "";
        }
        JSONArray parts = content.optJSONArray("parts");
        if (parts == null || parts.length() == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            JSONObject part = parts.optJSONObject(i);
            if (part == null || part.optBoolean("thought", false)) {
                continue;
            }
            String text = part.optString("text", "");
            if (!text.isEmpty()) {
                sb.append(text);
            }
        }
        String cleaned = sb.toString()
                .replace("¿", "")
                .replace("¡", "")
                .trim();
        return TRAILING_PERIOD_PATTERN.matcher(cleaned).replaceFirst("").trim();
    }

    /*************************************************************************
     * COOLDOWN & QUOTA TRACKING
     *************************************************************************/

    private static void applyGeminiCooldown(
            SharedPreferences prefs,
            String modelId,
            int status,
            String errText) {
        long now = System.currentTimeMillis();
        if (status == 429) {
            boolean isDaily = errText != null && DAILY_QUOTA_PATTERN.matcher(errText).find();
            long last429 = getStateLong(prefs, KEY_LAST_429_PREFIX + modelId);
            boolean isRepeat = last429 > 0L && (now - last429) < REPEAT_429_WINDOW_MS;
            if (isDaily || isRepeat) {
                setStateLong(prefs, KEY_SKIP_PREFIX + modelId, getNextPacificMidnightMs(now));
                removeStateKey(prefs, KEY_LAST_429_PREFIX + modelId);
            } else {
                setStateLong(prefs, KEY_SKIP_PREFIX + modelId, now + COOLDOWN_429_MS);
                setStateLong(prefs, KEY_LAST_429_PREFIX + modelId, now);
            }
        } else if (status == 404) {
            setStateLong(prefs, KEY_SKIP_PREFIX + modelId, getNextPacificMidnightMs(now));
        } else if (status == 503) {
            setStateLong(prefs, KEY_SKIP_PREFIX + modelId, now + COOLDOWN_503_MS);
        }
    }

    private static long getNextPacificMidnightMs(long nowMs) {
        try {
            Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
            cal.setTimeInMillis(nowMs);
            long elapsedSec = cal.get(Calendar.HOUR_OF_DAY) * 3600L
                    + cal.get(Calendar.MINUTE) * 60L
                    + cal.get(Calendar.SECOND);
            long secLeft = 86400L - elapsedSec + 60L;
            if (secLeft > 60L && secLeft <= 86460L) {
                return nowMs + secLeft * 1000L;
            }
        } catch (Throwable ignored) {
            // Fall back to 12-hour cooldown.
        }
        return nowMs + FALLBACK_MIDNIGHT_OFFSET_MS;
    }

    /*************************************************************************
     * INPUT CAPTURE, EDITOR REPLACEMENT & CLIPBOARD HELPERS
     *************************************************************************/

    private static InputSnapshot captureInputSnapshot(InputConnection connection) {
        CharSequence selected = connection.getSelectedText(0);
        if (selected != null && selected.length() > 0) {
            return new InputSnapshot(selected.toString(), true);
        }
        ExtractedText extracted = connection.getExtractedText(new ExtractedTextRequest(), 0);
        if (extracted != null && extracted.text != null) {
            return new InputSnapshot(extracted.text.toString(), false);
        }
        CharSequence before = connection.getTextBeforeCursor(FALLBACK_SURROUNDING_CHARS, 0);
        CharSequence after = connection.getTextAfterCursor(FALLBACK_SURROUNDING_CHARS, 0);
        String fullText = (before != null ? before.toString() : "")
                + (after != null ? after.toString() : "");
        return new InputSnapshot(fullText, false);
    }

    private static void deliverResultToEditor(
            final WeakReference<Context> uiContextRef,
            final Context app,
            final InputConnection connection,
            final InputSnapshot snapshot,
            final String resultText) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                if (applyTextToConnection(connection, snapshot, resultText)) {
                    return;
                }
                // If the field closed or lost focus while waiting, preserve the result on clipboard.
                if (copyToClipboard(app, resultText)) {
                    showToast(resolveToastContext(uiContextRef, app), "Response copied to clipboard");
                }
            }
        });
    }

    private static boolean applyTextToConnection(
            InputConnection connection,
            InputSnapshot snapshot,
            String resultText) {
        if (connection == null) {
            return false;
        }
        try {
            if (snapshot.hasSelection) {
                CharSequence currentSel = connection.getSelectedText(0);
                if (currentSel == null || currentSel.length() == 0) {
                    return false;
                }
                connection.beginBatchEdit();
                boolean committed = connection.commitText(resultText, 1);
                connection.endBatchEdit();
                return committed;
            }

            if (snapshot.text.isEmpty()) {
                connection.beginBatchEdit();
                boolean committed = connection.commitText(resultText, 1);
                connection.endBatchEdit();
                return committed;
            }

            ExtractedText current = connection.getExtractedText(new ExtractedTextRequest(), 0);
            if (current != null && current.text != null) {
                connection.beginBatchEdit();
                connection.setSelection(0, current.text.length());
                boolean committed = connection.commitText(resultText, 1);
                connection.endBatchEdit();
                return committed;
            }

            CharSequence before = connection.getTextBeforeCursor(FALLBACK_SURROUNDING_CHARS, 0);
            CharSequence after = connection.getTextAfterCursor(FALLBACK_SURROUNDING_CHARS, 0);
            if (before == null && after == null) {
                return false;
            }
            connection.beginBatchEdit();
            connection.deleteSurroundingText(
                    before != null ? before.length() : 0,
                    after != null ? after.length() : 0);
            boolean committed = connection.commitText(resultText, 1);
            connection.endBatchEdit();
            return committed;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String readClipboardText(Context context) {
        try {
            ClipboardManager manager =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (manager == null || !manager.hasPrimaryClip()) {
                return "";
            }
            ClipData clip = manager.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                return "";
            }
            CharSequence text = clip.getItemAt(0).coerceToText(context);
            return text != null ? text.toString() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean copyToClipboard(Context context, String text) {
        try {
            ClipboardManager manager =
                    (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (manager == null) {
                return false;
            }
            manager.setPrimaryClip(ClipData.newPlainText("Gemini", text));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /*************************************************************************
     * STATE STORAGE, LOGGING & UTILITY HELPERS
     *************************************************************************/

    private static Context getAppContext(Context context) {
        Context app = context.getApplicationContext();
        return app != null ? app : context;
    }

    private static SharedPreferences getStatePrefs(Context app) {
        try {
            return app.getSharedPreferences(STATE_PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String getStateString(SharedPreferences prefs, String key) {
        if (prefs == null) {
            return "";
        }
        try {
            String value = prefs.getString(key, "");
            return value != null ? value : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static long getStateLong(SharedPreferences prefs, String key) {
        if (prefs == null) {
            return 0L;
        }
        try {
            return prefs.getLong(key, 0L);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static void setStateString(SharedPreferences prefs, String key, String value) {
        if (prefs == null) {
            return;
        }
        try {
            prefs.edit().putString(key, value).apply();
        } catch (Throwable ignored) {
            // Best-effort state persistence.
        }
    }

    private static void setStateLong(SharedPreferences prefs, String key, long value) {
        if (prefs == null) {
            return;
        }
        try {
            prefs.edit().putLong(key, value).apply();
        } catch (Throwable ignored) {
            // Best-effort state persistence.
        }
    }

    private static void removeStateKey(SharedPreferences prefs, String key) {
        if (prefs == null) {
            return;
        }
        try {
            prefs.edit().remove(key).apply();
        } catch (Throwable ignored) {
            // Best-effort state persistence.
        }
    }

    private static void logError(Context app, String errMsg) {
        if (errMsg == null || errMsg.isEmpty()) {
            return;
        }
        String timestamp = "";
        try {
            SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            timestamp = "[" + fmt.format(new Date()) + "] ";
        } catch (Throwable ignored) {
            // Proceed without timestamp.
        }
        String entry = timestamp + errMsg;
        if (entry.length() > MAX_ERROR_LOG_CHARS) {
            entry = entry.substring(0, MAX_ERROR_LOG_CHARS);
        }
        setStateString(getStatePrefs(app), KEY_LAST_ERROR, entry);
    }

    private static void showToast(final Context uiContext, final String message) {
        if (uiContext == null || message == null || message.isEmpty()) {
            return;
        }
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                dismissActiveOverlayToast();
                if (activeSystemToast != null) {
                    try {
                        activeSystemToast.cancel();
                    } catch (Throwable ignored) {
                        // Best-effort cancellation.
                    }
                    activeSystemToast = null;
                }
                if (tryShowImeOverlayToast(uiContext, message)) {
                    return;
                }
                try {
                    activeSystemToast = Toast.makeText(
                            getAppContext(uiContext), message, Toast.LENGTH_SHORT);
                    activeSystemToast.show();
                } catch (Throwable ignored) {
                    // Best-effort fallback toast.
                }
            }
        });
    }

    private static Context resolveToastContext(WeakReference<Context> uiContextRef, Context app) {
        Context uiContext = uiContextRef != null ? uiContextRef.get() : null;
        return uiContext != null ? uiContext : app;
    }

    private static boolean tryShowImeOverlayToast(Context context, String message) {
        try {
            InputMethodService service = unwrapInputMethodService(context);
            if (service == null || !service.isInputViewShown() || service.getWindow() == null) {
                return false;
            }
            Window window = service.getWindow().getWindow();
            if (window == null) {
                return false;
            }
            View decorView = window.getDecorView();
            if (!(decorView instanceof FrameLayout) || !decorView.isAttachedToWindow()) {
                return false;
            }
            final FrameLayout host = (FrameLayout) decorView;
            Context viewContext = decorView.getContext() != null ? decorView.getContext() : context;

            final TextView toastView = new TextView(viewContext);
            toastView.setText(message);
            toastView.setTextColor(Color.WHITE);
            toastView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            toastView.setGravity(Gravity.CENTER);
            toastView.setClickable(false);
            toastView.setFocusable(false);

            int padH = dp(viewContext, 16);
            int padV = dp(viewContext, 9);
            toastView.setPadding(padH, padV, padH, padV);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(OVERLAY_TOAST_BG_COLOR);
            bg.setCornerRadius(dp(viewContext, 18));
            toastView.setBackground(bg);
            toastView.setElevation(dp(viewContext, 8));

            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            params.bottomMargin = dp(viewContext, OVERLAY_TOAST_BOTTOM_MARGIN_DP);
            params.leftMargin = dp(viewContext, 16);
            params.rightMargin = dp(viewContext, 16);

            host.addView(toastView, params);
            activeOverlayView = new WeakReference<TextView>(toastView);
            activeOverlayRemoval = new Runnable() {
                @Override
                public void run() {
                    removeViewFromParent(toastView);
                    if (activeOverlayView != null && activeOverlayView.get() == toastView) {
                        activeOverlayView = null;
                        activeOverlayRemoval = null;
                    }
                }
            };
            MAIN_HANDLER.postDelayed(activeOverlayRemoval, OVERLAY_TOAST_DURATION_MS);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void dismissActiveOverlayToast() {
        if (activeOverlayRemoval != null) {
            MAIN_HANDLER.removeCallbacks(activeOverlayRemoval);
            activeOverlayRemoval = null;
        }
        if (activeOverlayView != null) {
            removeViewFromParent(activeOverlayView.get());
            activeOverlayView = null;
        }
    }

    private static void removeViewFromParent(View view) {
        if (view == null) {
            return;
        }
        try {
            ViewParent parent = view.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(view);
            }
        } catch (Throwable ignored) {
            // Best-effort cleanup.
        }
    }

    private static InputMethodService unwrapInputMethodService(Context context) {
        Context current = context;
        for (int depth = 0; current != null && depth < 12; depth++) {
            if (current instanceof InputMethodService) {
                return (InputMethodService) current;
            }
            if (!(current instanceof ContextWrapper)) {
                return null;
            }
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == current) {
                return null;
            }
            current = base;
        }
        return null;
    }

    private static int dp(Context context, int value) {
        float density = context != null && context.getResources() != null
                ? context.getResources().getDisplayMetrics().density
                : 1f;
        return Math.round(value * density);
    }

    private static String normalizeLineEndings(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return LINE_ENDING_PATTERN.matcher(text).replaceAll("\n");
    }

    private static String readStreamUtf8(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int read;
            while ((read = stream.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
            }
            return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            stream.close();
        }
    }

    private static long parseLongSafe(String raw) {
        if (raw == null || raw.isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException ignored) {
            return 0L;
        }
    }

    private static String formatThrowable(Throwable err) {
        if (err == null) {
            return "Unknown error";
        }
        String msg = err.getMessage();
        return (msg != null && !msg.isEmpty()) ? msg : err.getClass().getSimpleName();
    }

    private static String joinList(List<String> items, String delimiter) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(delimiter);
            }
            sb.append(items.get(i));
        }
        return sb.toString();
    }

    private static String truncate(String text, int maxLen) {
        if (text == null || text.length() <= maxLen) {
            return text != null ? text : "";
        }
        return text.substring(0, maxLen);
    }

    /*************************************************************************
     * DATA HOLDERS
     *************************************************************************/

    private static final class ModelSpec {
        final String id;
        final String label;
        final boolean useThinkingLow;
        final boolean trackCooldown;

        ModelSpec(String id, String label, boolean useThinkingLow, boolean trackCooldown) {
            this.id = id;
            this.label = label;
            this.useThinkingLow = useThinkingLow;
            this.trackCooldown = trackCooldown;
        }
    }

    private static final class InputSnapshot {
        final String text;
        final boolean hasSelection;

        InputSnapshot(String text, boolean hasSelection) {
            this.text = text != null ? text : "";
            this.hasSelection = hasSelection;
        }
    }

    private static final class HttpResponse {
        final int status;
        final String body;

        HttpResponse(int status, String body) {
            this.status = status;
            this.body = body;
        }

        boolean isOk() {
            return status >= 200 && status < 300;
        }
    }

    private static final class GeminiResult {
        final boolean ok;
        final String text;

        private GeminiResult(boolean ok, String text) {
            this.ok = ok;
            this.text = text;
        }

        static GeminiResult success(String text) {
            return new GeminiResult(true, text);
        }

        static GeminiResult failure() {
            return new GeminiResult(false, null);
        }
    }
}
