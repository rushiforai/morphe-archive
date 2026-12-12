/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10
 * Modified by lavinhoque33, 2026-12-11
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.voiceovertranslation;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.util.ArrayList;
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
     * The connection test request: the same fields as {@link #buildCustomBody}, with one short prompt so that
     * the answer is a single word and the test costs as few tokens as possible.
     */
    static JSONObject buildConnectionTestBody(String model) throws JSONException {
        JSONObject userMessage = new JSONObject()
                .put("role", "user")
                .put("content", "Reply with the single word OK.");

        return new JSONObject()
                .put("model", model)
                .put("messages", new JSONArray().put(userMessage));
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
     * Extracts the error text of a chat completions error body. Understands the OpenAI form
     * ({@code {"error": {"message": ...}}} or {@code {"error": "..."}}), the FastAPI form used by
     * gateways ({@code {"detail": {"message": ...}}} or {@code {"detail": "..."}}), a top level
     * {@code message}, and a short plain text body such as a firewall's {@code error code: 1010}.
     *
     * @return the error message, or an empty string if the body carries none.
     */
    static String parseErrorMessage(@Nullable String errorBody) {
        if (errorBody == null) return "";

        String body = errorBody.trim();
        if (body.isEmpty()) return "";
        if (!body.startsWith("{")) return looksLikeMarkup(body) ? "" : body;

        try {
            JSONObject json = new JSONObject(body);
            String message = messageOf(json.opt("error"));
            if (message.isEmpty()) message = messageOf(json.opt("detail"));
            return message.isEmpty() ? json.optString("message", "") : message;
        } catch (Exception ex) {
            return "";
        }
    }

    private static boolean looksLikeMarkup(String text) {
        return text.startsWith("<");
    }

    /** The message of an error value that is a string, an object with a message, or a list of those. */
    private static String messageOf(@Nullable Object error) {
        if (error instanceof String) return (String) error;
        if (error instanceof JSONObject) {
            // FastAPI validation errors name the text "msg".
            JSONObject object = (JSONObject) error;
            return object.optString("message", object.optString("msg", ""));
        }
        if (error instanceof JSONArray && ((JSONArray) error).length() > 0) {
            return messageOf(((JSONArray) error).opt(0));
        }
        return "";
    }

    private static String describeError(String body) {
        String message = parseErrorMessage(body);
        return message.isEmpty() ? "" : ": " + message;
    }

    /**
     * Removes the API key from text that is about to be shown or logged, in case a server echoes it back.
     * Also removes the key as it is written inside a JSON string, where a server escapes some characters.
     */
    static String redactKey(String text, String apiKey) {
        if (apiKey.isEmpty()) return text;

        String redacted = text.replace(apiKey, "***");
        String quoted = JSONObject.quote(apiKey);
        String escaped = quoted.substring(1, quoted.length() - 1);
        return escaped.equals(apiKey) ? redacted : redacted.replace(escaped, "***");
    }

    /**
     * Short reason for a request that failed before or while reading the response, for a toast.
     * Includes the exception type, which tells a DNS failure from a timeout or a TLS error, and never the key.
     */
    static String describeFailure(Throwable failure, String apiKey, int maxChars) {
        String message = failure.getMessage();
        String text = failure.getClass().getSimpleName()
                + (message == null || message.isEmpty() ? "" : ": " + message);
        return truncate(redactKey(text, apiKey), maxChars);
    }

    /** Cuts long server text so it fits a toast. */
    static String truncate(String text, int maxChars) {
        return text.length() > maxChars ? text.substring(0, maxChars) + "…" : text;
    }

    /**
     * Assigns a numbered output line ("3: text", "3. text" or "3) text") to its slot in {@code result}.
     *
     * @return true if the line carried a number inside {@code 1..segmentCount} and text.
     */
    static boolean parseNumberedLine(String line, List<String> result, int segmentCount) {
        int i = 0;
        while (i < line.length() && Character.isDigit(line.charAt(i))) i++;
        if (i == 0 || i >= line.length()) return false;

        final char separator = line.charAt(i);
        if (separator != ':' && separator != '.' && separator != ')') return false;

        try {
            final int number = Integer.parseInt(line.substring(0, i));
            String text = line.substring(i + 1).trim();
            if (number >= 1 && number <= segmentCount && !text.isEmpty()) {
                result.set(number - 1, text);
                return true;
            }
        } catch (NumberFormatException ex) {
            return false;
        }
        return false;
    }

    /** Strips a leading line number ("3: ", "3. ", "3) ") if present, returning the remaining text. */
    static String stripNumberPrefix(String line) {
        int i = 0;
        final int lineLength = line.length();
        while (i < lineLength && Character.isDigit(line.charAt(i))) i++;
        if (i > 0 && i < lineLength) {
            final char separator = line.charAt(i);
            if (separator == ':' || separator == '.' || separator == ')') {
                return line.substring(i + 1).trim();
            }
        }
        return line;
    }

    /**
     * Maps unnumbered or mis-numbered model output to segments by position. Succeeds only when the
     * stripped, non-empty line count matches the segment count exactly, so a merged or padded
     * response (which cannot be mapped safely) is rejected rather than scrambled across segments.
     */
    @Nullable
    static List<String> positionalFallback(String raw, int segmentCount) {
        List<String> lines = new ArrayList<>(segmentCount);
        for (String line : raw.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            lines.add(stripNumberPrefix(trimmed));
        }
        return lines.size() == segmentCount ? lines : null;
    }

    /**
     * Reads a whole non-streamed answer: numbered lines are assigned to their slots, and output
     * without usable numbers falls back to line positions.
     *
     * @return one entry per input line, null where the model returned nothing usable for it.
     */
    static List<String> parseNumberedOutput(String raw, int segmentCount) {
        List<String> result = new ArrayList<>(segmentCount);
        for (int i = 0; i < segmentCount; i++) result.add(null);

        int matched = 0;
        for (String line : raw.split("\n")) {
            if (parseNumberedLine(line.trim(), result, segmentCount)) matched++;
        }
        if (matched == segmentCount) return result;

        List<String> positional = positionalFallback(raw, segmentCount);
        return positional != null ? positional : result;
    }
}
