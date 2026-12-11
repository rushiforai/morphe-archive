/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.util.List;
import java.util.Locale;

/**
 * Request and response handling shared by the OpenAI chat completions style translation providers
 * (OpenRouter and the custom OpenAI-compatible provider). Contains no networking or Android code.
 */
final class OpenAiChatProtocol {

    private static final String CHAT_COMPLETIONS_PATH = "/chat/completions";

    private OpenAiChatProtocol() {
    }

    /**
     * Builds the chat completions endpoint from a user entered base URL.
     *
     * <p>Whitespace and trailing slashes are ignored, and a base URL that already ends with
     * {@code /chat/completions} is accepted as is. Anything that is not an {@code http} or
     * {@code https} URL with a host, or that carries a query or fragment (which the endpoint path
     * cannot be appended to), is rejected.
     *
     * @return the endpoint URL, or null if the base URL is empty or malformed.
     */
    @Nullable
    static String buildChatCompletionsUrl(@Nullable String baseUrl) {
        if (baseUrl == null) return null;

        String base = stripTrailingSlashes(baseUrl.trim());
        if (base.toLowerCase(Locale.ROOT).endsWith(CHAT_COMPLETIONS_PATH)) {
            base = stripTrailingSlashes(base.substring(0, base.length() - CHAT_COMPLETIONS_PATH.length()));
        }
        if (!hasHttpSchemeAndHost(base)) return null;

        return base + CHAT_COMPLETIONS_PATH;
    }

    private static String stripTrailingSlashes(String text) {
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) == '/') end--;
        return text.substring(0, end);
    }

    private static boolean hasHttpSchemeAndHost(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            if (scheme == null) return false;
            if (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")) return false;

            String host = uri.getHost();
            if (host == null || host.isEmpty()) return false;

            return uri.getRawQuery() == null && uri.getRawFragment() == null;
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * @return the host of an endpoint URL for logging, never the path or credentials.
     */
    static String hostForLog(String endpointUrl) {
        try {
            String host = new URI(endpointUrl).getHost();
            return host != null ? host : "?";
        } catch (Exception ex) {
            return "?";
        }
    }

    /** The numbered caption lines sent to the model, one "N: text" per line. */
    static String buildNumberedLines(List<String> lines) {
        StringBuilder joined = new StringBuilder();
        for (int i = 0, size = lines.size(); i < size; i++) {
            if (i > 0) joined.append('\n');
            joined.append(i + 1).append(": ").append(lines.get(i));
        }
        return joined.toString();
    }

    /**
     * The system and user messages that ask for a numbered line by line translation.
     * Numbering each line stops the model from silently merging or skipping lines.
     */
    static JSONArray buildMessages(List<String> lines, String targetLangTag) throws JSONException {
        String targetLangName = Locale.forLanguageTag(targetLangTag).getDisplayLanguage(Locale.ENGLISH);
        JSONObject systemMessage = new JSONObject()
                .put("role", "system")
                .put("content", "Translate numbered YouTube caption lines to " + targetLangName
                        + " (" + targetLangTag + "). "
                        + "The text may have misspellings or noise - translate the intent. "
                        + "Prefix each translation with its original line number and a colon. "
                        + "One line per number. Do not merge or skip.");
        JSONObject userMessage = new JSONObject()
                .put("role", "user")
                .put("content", buildNumberedLines(lines));

        return new JSONArray().put(systemMessage).put(userMessage);
    }

    /**
     * OpenRouter request: a streamed response with deterministic output, routed to the provider
     * with the lowest time to first token.
     */
    static JSONObject buildOpenRouterBody(String model, List<String> lines, String targetLangTag)
            throws JSONException {
        return new JSONObject()
                .put("model", model)
                .put("temperature", 0)
                .put("stream", true)
                .put("max_tokens", lines.size() * 30)
                .put("provider", new JSONObject().put("sort", "latency"))
                .put("messages", buildMessages(lines, targetLangTag));
    }

    /**
     * Custom provider request: only the fields every OpenAI-compatible server accepts. Sampling and
     * token limit fields are left out because some models reject them.
     */
    static JSONObject buildCustomBody(String model, List<String> lines, String targetLangTag)
            throws JSONException {
        return new JSONObject()
                .put("model", model)
                .put("messages", buildMessages(lines, targetLangTag));
    }

    /**
     * Reads {@code choices[0].message.content} from a non-streamed chat completions response.
     *
     * @throws JSONException if the body is not JSON or has no message content, which includes
     *                       error bodies served with a success status.
     */
    static String parseMessageContent(String responseBody) throws JSONException {
        JSONObject json = new JSONObject(responseBody);
        JSONArray choices = json.optJSONArray("choices");
        if (choices == null || choices.length() == 0) {
            throw new JSONException("Response has no choices" + describeError(responseBody));
        }

        JSONObject message = choices.getJSONObject(0).optJSONObject("message");
        if (message == null || message.isNull("content")) {
            throw new JSONException("Response has no message content");
        }
        return message.getString("content");
    }

    /**
     * Extracts the error text of an OpenAI style error body ({@code {"error": {"message": ...}}} or
     * {@code {"error": "..."}}).
     *
     * @return the error message, or an empty string if the body carries none.
     */
    static String parseErrorMessage(@Nullable String errorBody) {
        if (errorBody == null || errorBody.isEmpty()) return "";
        try {
            JSONObject json = new JSONObject(errorBody);
            JSONObject error = json.optJSONObject("error");
            if (error != null) return error.optString("message", "");
            return json.isNull("error") ? "" : json.optString("error", "");
        } catch (Exception ex) {
            return "";
        }
    }

    private static String describeError(String body) {
        String message = parseErrorMessage(body);
        return message.isEmpty() ? "" : ": " + message;
    }

    /** Removes the API key from text that is about to be logged, in case a server echoes it back. */
    static String redactKey(String text, String apiKey) {
        if (apiKey.isEmpty()) return text;
        return text.replace(apiKey, "***");
    }
}
