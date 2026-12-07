package io.github.sabopura.violatv.layout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Twitch's GraphQL answers as React Native's shared hooks (ReactAnswers) hand them to the features: a feature
 * that changes answers says which it wants (by a key in them, or by the name of their query) and how it changes
 * one, and this finds them in a body, which is one answer or a list of answers to queries sent together.
 * Every React Native response passes here, so most (feeds of events, flags, images) are let through after a
 * look at their bytes, unparsed; an answer whose shape a feature does not know is left as it is.
 */
final class GqlAnswers {
    private static final String OPERATION = "operationName";

    /** A change to one answer: true when it changed something. */
    interface Change {
        boolean apply(JSONObject answer) throws JSONException;
    }

    private GqlAnswers() {
    }

    /** Whether [body] could be an answer: a JSON object or a list of them. */
    static boolean json(byte[] body) {
        return body != null && body.length >= 2 && (body[0] == '{' || body[0] == '[');
    }

    /** Whether [body], text as the app hands it over, could be an answer; it is looked at, not copied. */
    static boolean json(String body) {
        return body.length() >= 2 && (body.charAt(0) == '{' || body.charAt(0) == '[');
    }

    /** True when [body] has [name] as a quoted word, which every JSON key is. */
    static boolean holds(byte[] body, String name) {
        return at(body, name, 0) >= 0;
    }

    /** True when [body] answers one of [operations], by the query's name Twitch's server repeats in every answer. */
    static boolean answers(byte[] body, Set<String> operations) {
        for (int at = at(body, OPERATION, 0); at >= 0; at = at(body, OPERATION, at + 1)) {
            int i = at + OPERATION.length() + 2;
            while (i < body.length && (body[i] == ':' || body[i] == ' ')) i++;
            if (i >= body.length || body[i] != '"') continue;
            int end = i + 1;
            while (end < body.length && body[end] != '"') end++;
            if (end < body.length && operations.contains(new String(body, i + 1, end - i - 1, StandardCharsets.UTF_8))) return true;
        }
        return false;
    }

    /** Where [name] starts as a quoted word in [body] (at its opening quote), from [from] on; -1 when it is not there. */
    private static int at(byte[] body, String name, int from) {
        int length = name.length(), last = body.length - length - 2;
        char first = name.charAt(0);
        for (int i = from; i <= last; i++) {
            if (body[i] != '"' || body[i + 1] != first || body[i + length + 1] != '"') continue;
            int matched = 1;
            while (matched < length && body[i + 1 + matched] == name.charAt(matched)) matched++;
            if (matched == length) return i;
        }
        return -1;
    }

    /** [body] with [change] made to each answer in it, or null when it changed none. */
    static String each(String body, Change change) throws JSONException {
        JSONTokener text = new JSONTokener(body);
        Object root = text.nextValue();
        // More after the first value is not one answer: written back, the rest would be lost.
        if (text.nextClean() != 0) return null;
        boolean changed = false;
        if (root instanceof JSONObject) {
            changed = change.apply((JSONObject) root);
        } else if (root instanceof JSONArray) {
            // Queries sent together are answered as a list.
            JSONArray answers = (JSONArray) root;
            for (int i = 0; i < answers.length(); i++) {
                JSONObject answer = answers.optJSONObject(i);
                if (answer != null) changed |= change.apply(answer);
            }
        }
        return changed ? root.toString() : null;
    }

    /** [body] with [change] made to each answer in it, or [body] itself when it changed none. */
    static byte[] each(byte[] body, Change change) throws JSONException {
        String changed = each(new String(body, StandardCharsets.UTF_8), change);
        return changed == null ? body : changed.getBytes(StandardCharsets.UTF_8);
    }

    /** A text value of [object], or null when there is none: Android's optString reads a JSON null as "null". */
    static String text(JSONObject object, String key) {
        Object value = object == null ? null : object.opt(key);
        return value instanceof String ? (String) value : null;
    }

    /** The name of the query an answer is for, which Twitch's server repeats in every answer. */
    static String operation(JSONObject answer) {
        JSONObject extensions = answer.optJSONObject("extensions");
        return extensions == null ? null : extensions.optString(OPERATION, null);
    }
}
