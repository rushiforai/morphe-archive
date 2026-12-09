package dev.zioyre.ramblercustomendpoint.protocol;

import dev.zioyre.ramblercustomendpoint.CustomEndpointSettings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Builds Protocol v1 client frames and enforces every privacy rule in one place:
 * <ul>
 *   <li>{@code app_context} is {@code null} unless "Forward App Context" is on.</li>
 *   <li>{@code append_only=true} ⇒ {@code before_cursor}/{@code after_cursor} are empty strings.</li>
 *   <li>{@code selected_text} is only sent for selected-text voice editing ("Edit selected text by
 *       voice" on and a non-empty selection), and is the selection only.</li>
 *   <li>Password / no-personalized-learning fields never forward surrounding or selected text.</li>
 *   <li>{@code dictionary_words} is {@code []} unless "Forward Personal Dictionary" is on.</li>
 * </ul>
 */
public final class StartMessageBuilder {
    public static final int PROTOCOL_VERSION = 1;
    public static final int SAMPLE_RATE = 16000;
    public static final int MAX_CONTEXT_CHARS = 1000;
    public static final int MAX_DICTIONARY_WORDS = 500;
    public static final int MAX_INSTRUCTION_CHARS = 4000;
    /** Selections longer than this are not voice-edited (see {@code isEditableSelection}). */
    public static final int MAX_SELECTION_CHARS = 4000;

    private StartMessageBuilder() {
    }

    public static JSONObject buildStart(
            String sessionId, CustomEndpointSettings.Snapshot settings, DictationContext ctx)
            throws JSONException {
        DictationContext c = ctx == null ? DictationContext.empty() : ctx;
        JSONObject start = new JSONObject();
        start.put("type", "start");
        start.put("protocol_version", PROTOCOL_VERSION);
        start.put("session_id", sessionId);

        JSONObject audio = new JSONObject();
        audio.put("encoding", "pcm_s16le");
        audio.put("sample_rate", SAMPLE_RATE);
        audio.put("channels", 1);
        start.put("audio", audio);

        start.put("mode", settings.mode);
        start.put("language", "auto".equals(settings.language) ? "auto" : settings.language);

        JSONObject context = new JSONObject();
        String instruction = resolveInstruction(settings, c);
        context.put("custom_instruction", instruction);
        context.put("system_prompt", settings.systemPrompt == null ? "" : settings.systemPrompt);
        context.put("dictionary_words", settings.forwardDictionaryWords
                ? sanitizeWords(c.dictionaryWords) : new JSONArray());

        if (settings.forwardAppContext) {
            JSONObject app = new JSONObject();
            app.put("package_name", nullToEmpty(c.packageName));
            app.put("app_name", nullToEmpty(c.appName));
            app.put("input_type", c.inputType == null ? "text" : c.inputType);
            app.put("hint", c.sensitiveField ? "" : clip(nullToEmpty(c.hint), 200, false));
            context.put("app_context", app);
        } else {
            context.put("app_context", JSONObject.NULL);
        }

        context.put("append_only", settings.appendOnly);
        JSONObject surrounding = new JSONObject();
        boolean shareSurrounding = !settings.appendOnly && !c.sensitiveField;
        surrounding.put("before_cursor",
                shareSurrounding ? clip(nullToEmpty(c.beforeCursor), MAX_CONTEXT_CHARS, true) : "");
        boolean shareSelection = settings.editSelection && !c.sensitiveField;
        surrounding.put("selected_text",
                shareSelection ? clip(nullToEmpty(c.selectedText), MAX_SELECTION_CHARS, false) : "");
        surrounding.put("after_cursor",
                shareSurrounding ? clip(nullToEmpty(c.afterCursor), MAX_CONTEXT_CHARS, false) : "");
        context.put("surrounding_text", surrounding);
        start.put("context", context);

        JSONObject options = new JSONObject();
        options.put("streaming_partials", settings.streamingPartials);
        options.put("cleanup", settings.cleanup);
        start.put("options", options);
        return start;
    }

    /** True when {@code selection} qualifies for selected-text voice editing. */
    public static boolean isEditableSelection(CustomEndpointSettings.Snapshot settings,
            boolean sensitiveField, CharSequence selection) {
        return settings.editSelection && !sensitiveField && selection != null
                && selection.toString().trim().length() > 0
                && selection.length() <= MAX_SELECTION_CHARS;
    }

    public static String buildStop(String sessionId) throws JSONException {
        return new JSONObject().put("type", "stop").put("session_id", sessionId).toString();
    }

    public static String buildCancel(String sessionId) throws JSONException {
        return new JSONObject().put("type", "cancel").put("session_id", sessionId).toString();
    }

    static String resolveInstruction(CustomEndpointSettings.Snapshot settings, DictationContext c) {
        String own = settings.customInstruction == null ? "" : settings.customInstruction.trim();
        String re = settings.reuseRamblerEnhancementsRules && c.ramblerEnhancementsInstruction != null
                ? c.ramblerEnhancementsInstruction.trim() : "";
        String combined;
        if (!own.isEmpty() && !re.isEmpty() && !own.equals(re)) {
            combined = own + "\n" + re;
        } else if (!own.isEmpty()) {
            combined = own;
        } else {
            combined = re;
        }
        return clip(combined, MAX_INSTRUCTION_CHARS, false);
    }

    static JSONArray sanitizeWords(Iterable<String> words) {
        Set<String> unique = new LinkedHashSet<>();
        if (words != null) {
            for (String w : words) {
                if (w == null) {
                    continue;
                }
                String t = w.trim();
                if (t.isEmpty() || t.length() > 64 || t.indexOf('\n') >= 0) {
                    continue;
                }
                unique.add(t);
                if (unique.size() >= MAX_DICTIONARY_WORDS) {
                    break;
                }
            }
        }
        JSONArray arr = new JSONArray();
        for (String w : unique) {
            arr.put(w);
        }
        return arr;
    }

    /** Clips to {@code max} chars, keeping the tail (text nearest the cursor) when {@code keepTail}. */
    static String clip(String s, int max, boolean keepTail) {
        if (s.length() <= max) {
            return s;
        }
        return keepTail ? s.substring(s.length() - max) : s.substring(0, max);
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
