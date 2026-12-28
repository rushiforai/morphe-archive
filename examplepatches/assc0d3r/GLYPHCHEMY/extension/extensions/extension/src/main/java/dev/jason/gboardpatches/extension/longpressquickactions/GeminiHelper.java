package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.inputmethod.InputConnection;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import dev.jason.gboardpatches.extension.customsettings.CustomSettingsHelper;

/**
 * Gemini text actions for the G (Action 1) and Q (Action 2) KeyShortcut keys.
 *
 * <p>The API key and prompts live in {@link CustomSettingsHelper}; they are isolated from the
 * other AI features in this suite. Calls run on a single background thread and fall back through
 * three models when a model is rejected or rate limited.
 */
public final class GeminiHelper {
    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String[] MODELS = {
            "gemini-3-flash-preview",
            "gemini-3.6-flash",
            "gemini-flash-lite-latest"
    };
    private static final int CONNECT_TIMEOUT_MS = 4000;
    private static final int READ_TIMEOUT_MS = 9000;
    private static final int MAX_CLIPBOARD_CHARS = 4000;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final AtomicBoolean IN_FLIGHT = new AtomicBoolean(false);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile long lastFailureAtMs;

    private GeminiHelper() {
    }

    /**
     * Starts a Gemini action.
     *
     * @param action 1 for selection/source + custom instruction, 2 for clipboard conversation reply
     * @return true when a request was started
     */
    public static boolean performAction(Context context, InputConnection connection, int action) {
        if (context == null || connection == null) {
            return false;
        }
        String apiKey = CustomSettingsHelper.getGeminiApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            showToast(context, "Set the Gemini API key in Gboard Patches settings.");
            return false;
        }
        if (!IN_FLIGHT.compareAndSet(false, true)) {
            showToast(context, "Gemini request already running.");
            return false;
        }
        final Context appContext = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        final String key = apiKey.trim();
        final String source;
        final String instruction;
        final String prompt;
        try {
            String selected = readSelection(connection);
            String editorText = readEditorText(connection);
            if (action == 2) {
                String clipboard = readClipboard(appContext);
                if (clipboard != null && clipboard.length() > MAX_CLIPBOARD_CHARS) {
                    clipboard = clipboard.substring(0, MAX_CLIPBOARD_CHARS);
                }
                String basePrompt = CustomSettingsHelper.getGeminiAction2Prompt();
                prompt = basePrompt.isEmpty()
                        ? "Write a short natural reply to these messages. Reply with the reply text only."
                        : basePrompt;
                source = (clipboard == null ? "" : clipboard)
                        + (selected.isEmpty() ? "" : "\n\n" + selected)
                        + (editorText.isEmpty() ? "" : "\n\n" + editorText);
                instruction = prompt;
            } else {
                String basePrompt = CustomSettingsHelper.getGeminiAction1Prompt();
                String input = selected.isEmpty() ? editorText : selected;
                String[] split = splitSourceAndInstruction(input);
                if (split != null) {
                    source = split[0];
                    instruction = split[1];
                } else {
                    source = input;
                    instruction = basePrompt.isEmpty()
                            ? "Rewrite the text clearly. Return only the rewritten text."
                            : basePrompt;
                }
                prompt = instruction;
            }
        } catch (Throwable failure) {
            IN_FLIGHT.set(false);
            showToast(appContext, "Gemini: could not read the editor text.");
            return false;
        }
        if (source == null || source.trim().isEmpty()) {
            IN_FLIGHT.set(false);
            showToast(appContext, "Nothing to send to Gemini.");
            return false;
        }
        showToast(appContext, "Gemini is working...");
        final InputConnection target = connection;
        EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                String result = null;
                String error = null;
                try {
                    result = callModels(key, source, prompt);
                } catch (Throwable failure) {
                    error = failure.getClass().getSimpleName() + ": " + failure.getMessage();
                } finally {
                    IN_FLIGHT.set(false);
                }
                final String finalResult = result;
                final String finalError = error;
                MAIN_HANDLER.post(new Runnable() {
                    @Override
                    public void run() {
                        if (finalResult != null && !finalResult.isEmpty()) {
                            try {
                                target.beginBatchEdit();
                                target.finishComposingText();
                                target.commitText(finalResult, 1);
                                target.endBatchEdit();
                            } catch (Throwable ignored) {
                                // Editor changed while the request was running.
                            }
                        } else {
                            showToast(appContext, finalError == null
                                    ? "Gemini returned no text."
                                    : "Gemini error: " + finalError);
                        }
                    }
                });
            }
        });
        return true;
    }

    private static String[] splitSourceAndInstruction(String input) {
        if (input == null) {
            return null;
        }
        String[] separators = {"\n---\n", "\n\n\n\n"};
        for (String separator : separators) {
            int index = input.indexOf(separator);
            if (index > 0 && index + separator.length() < input.length()) {
                return new String[] {
                        input.substring(0, index).trim(),
                        input.substring(index + separator.length()).trim()
                };
            }
        }
        return null;
    }

    private static String callModels(String key, String source, String prompt)
            throws Exception {
        Exception lastError = null;
        for (String model : MODELS) {
            try {
                String response = request(model, key, source, prompt);
                if (response != null && !response.isEmpty()) {
                    return response;
                }
            } catch (RateLimitedException limited) {
                lastError = limited;
                lastFailureAtMs = System.currentTimeMillis();
            } catch (Exception failure) {
                lastError = failure;
            }
        }
        if (lastError != null) {
            throw lastError;
        }
        return null;
    }

    private static String request(String model, String key, String source, String prompt)
            throws Exception {
        URL url = new URL(ENDPOINT + model + ":generateContent?key="
                + URLEncoder.encode(key, "UTF-8"));
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(READ_TIMEOUT_MS);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        connection.setDoOutput(true);

        JSONObject body = new JSONObject();
        JSONArray contents = new JSONArray();
        JSONObject content = new JSONObject();
        content.put("role", "user");
        JSONArray parts = new JSONArray();
        JSONObject part = new JSONObject();
        part.put("text", "Text:\n" + source + "\n\nInstruction:\n" + prompt);
        parts.put(part);
        content.put("parts", parts);
        contents.put(content);
        body.put("contents", contents);

        byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);
        try (OutputStream out = connection.getOutputStream()) {
            out.write(payload);
        }
        int code = connection.getResponseCode();
        InputStream stream = code >= 400
                ? connection.getErrorStream() : connection.getInputStream();
        StringBuilder text = new StringBuilder();
        if (stream != null) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    text.append(line);
                }
            }
        }
        connection.disconnect();
        if (code == 429 || code == 503) {
            throw new RateLimitedException("HTTP " + code);
        }
        if (code >= 400) {
            throw new IllegalStateException("HTTP " + code);
        }
        return parseResponse(text.toString());
    }

    private static String parseResponse(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray candidates = root.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            return null;
        }
        JSONObject first = candidates.getJSONObject(0);
        JSONObject content = first.optJSONObject("content");
        if (content == null) {
            return null;
        }
        JSONArray parts = content.optJSONArray("parts");
        if (parts == null || parts.length() == 0) {
            return null;
        }
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            String text = parts.getJSONObject(i).optString("text", "");
            result.append(text);
        }
        return result.toString().trim();
    }

    private static String readSelection(InputConnection connection) {
        try {
            CharSequence selected = connection.getSelectedText(0);
            return selected == null ? "" : selected.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String readEditorText(InputConnection connection) {
        try {
            android.view.inputmethod.ExtractedText extracted = connection.getExtractedText(
                    new android.view.inputmethod.ExtractedTextRequest(), 0);
            if (extracted == null || extracted.text == null) {
                return "";
            }
            return extracted.text.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String readClipboard(Context context) {
        try {
            ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
            ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                return null;
            }
            CharSequence text = clip.getItemAt(0).getText();
            return text == null ? null : text.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void showToast(Context context, String message) {
        try {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // Toast can fail when no Looper is ready; the action still runs.
        }
    }

    private static final class RateLimitedException extends Exception {
        RateLimitedException(String message) {
            super(message);
        }
    }
}
