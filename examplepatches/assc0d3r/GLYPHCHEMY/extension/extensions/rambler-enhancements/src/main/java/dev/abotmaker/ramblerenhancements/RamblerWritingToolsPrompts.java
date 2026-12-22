package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Direct-Boot-safe storage for saved AI Write ("Describe your edit") custom instructions,
 * plus pure server prompt/response repair helpers for Gboard Writing Tools V2.
 */
public final class RamblerWritingToolsPrompts {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_KEY_SAVED_PROMPTS = "pref_rambler_ai_write_saved_prompts_v1";
    public static final String PREF_KEY_HIDDEN_BUILTIN_STYLES =
            "pref_rambler_ai_write_hidden_builtin_styles_v1";
    public static final String PREF_KEY_MAIN_PANEL_PLACEMENT =
            "pref_rambler_ai_write_main_placement_v1";

    public static final String PLACEMENT_AFTER_FIRST = "after_first";
    public static final String PLACEMENT_FIRST = "first";
    public static final String PLACEMENT_AFTER_BUILTIN = "after_builtin";

    public static final int MAX_SAVED_PROMPTS = 50;
    public static final int MAX_LABEL_LENGTH = 32;
    public static final int MAX_INSTRUCTION_LENGTH = 1000;

    public static final class BuiltInStyle {
        public final String key;
        public final String label;
        public final String summary;

        BuiltInStyle(String key, String label, String summary) {
            this.key = key;
            this.label = label;
            this.summary = summary;
        }
    }

    public static final List<BuiltInStyle> BUILT_IN_STYLES;

    static {
        List<BuiltInStyle> styles = new ArrayList<BuiltInStyle>();
        styles.add(new BuiltInStyle("proofread", "Proofread", "Fix grammar and spelling"));
        styles.add(new BuiltInStyle("rephrase", "Rephrase", "Rewrite with fresh wording"));
        styles.add(new BuiltInStyle("professional", "Professional", "Formal, work-ready tone"));
        styles.add(new BuiltInStyle("friendly", "Friendly", "Warm and casual tone"));
        styles.add(new BuiltInStyle("emojify", "Emojify", "Add expressive emojis"));
        styles.add(new BuiltInStyle("elaborate", "Elaborate", "Expand with more detail"));
        styles.add(new BuiltInStyle("shorten", "Shorten", "Condense into fewer words"));
        styles.add(new BuiltInStyle("image", "Image", "Image style (when available)"));
        BUILT_IN_STYLES = Collections.unmodifiableList(styles);
    }

    public static final String DEFAULT_SERVER_MODEL_VERSION = "composer_stylization_base";
    private static final String BROKEN_CONFIG_MODEL_VERSION = "202504090000_writing_tools_config";

    private static final Pattern CLOSED_DRAFT_PATTERN = Pattern.compile(
            "<DRAFT>\\s*(.*?)\\s*</DRAFT>",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern OPEN_DRAFT_PATTERN = Pattern.compile(
            "<DRAFT>\\s*(.+?)(?=\\s*(?:</DRAFT>|<DRAFT>|<EXAMPLE>|</EXAMPLE>|<INSTRUCTION_CLASS>|---\\s*$|$))",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);

    public static final class SavedPrompt {
        public final String id;
        public final String label;
        public final String instruction;
        public final boolean showInMainPanel;

        public SavedPrompt(String id, String label, String instruction) {
            this(id, label, instruction, true);
        }

        public SavedPrompt(
                String id, String label, String instruction, boolean showInMainPanel) {
            this.id = id == null ? "" : id.trim();
            this.instruction = normalizeInstruction(instruction);
            String cleanLabel = normalizeLabel(label);
            this.label = cleanLabel.isEmpty() ? deriveLabel(this.instruction) : cleanLabel;
            this.showInMainPanel = showInMainPanel;
        }

        public String displayLabel() {
            return label.isEmpty() ? deriveLabel(instruction) : label;
        }
    }

    public static final class StarterTemplate {
        public final String label;
        public final String instruction;

        StarterTemplate(String label, String instruction) {
            this.label = label;
            this.instruction = instruction;
        }
    }

    public static final List<StarterTemplate> STARTER_TEMPLATES;

    static {
        List<StarterTemplate> templates = new ArrayList<StarterTemplate>();
        templates.add(new StarterTemplate(
                "Fix grammar",
                "Fix grammar, spelling, and awkward phrasing while keeping my natural tone."));
        templates.add(new StarterTemplate(
                "Make concise",
                "Make this shorter and clearer without losing any key information."));
        templates.add(new StarterTemplate(
                "Professional",
                "Rewrite in a clear, polite, and professional tone."));
        templates.add(new StarterTemplate(
                "Casual & friendly",
                "Rewrite in a warm, casual, and friendly tone."));
        templates.add(new StarterTemplate(
                "Bullet points",
                "Reorganize this into concise, easy-to-scan bullet points."));
        templates.add(new StarterTemplate(
                "Translate to English",
                "Translate this into natural, fluent English preserving the exact meaning."));
        templates.add(new StarterTemplate(
                "Translate to French",
                "Translate this into natural, fluent French preserving the exact meaning."));
        STARTER_TEMPLATES = Collections.unmodifiableList(templates);
    }

    private RamblerWritingToolsPrompts() {
    }

    public static String normalizeInstruction(String instruction) {
        if (instruction == null) {
            return "";
        }
        String trimmed = instruction.trim();
        if (trimmed.length() > MAX_INSTRUCTION_LENGTH) {
            return trimmed.substring(0, MAX_INSTRUCTION_LENGTH).trim();
        }
        return trimmed;
    }

    public static String normalizeLabel(String label) {
        if (label == null) {
            return "";
        }
        String collapsed = label.replace('\n', ' ').replace('\r', ' ').trim()
                .replaceAll("\\s+", " ");
        if (collapsed.length() > MAX_LABEL_LENGTH) {
            return collapsed.substring(0, MAX_LABEL_LENGTH).trim();
        }
        return collapsed;
    }

    public static String deriveLabel(String instruction) {
        String normalized = normalizeInstruction(instruction);
        if (normalized.isEmpty()) {
            return "Saved prompt";
        }
        String singleLine = normalized.replace('\n', ' ').replace('\r', ' ')
                .replaceAll("\\s+", " ").trim();
        String candidate = singleLine;
        int maxAutoLen = 24;
        if (candidate.length() > maxAutoLen) {
            int cut = candidate.lastIndexOf(' ', maxAutoLen);
            if (cut >= 8) {
                candidate = candidate.substring(0, cut).trim() + "\u2026";
            } else {
                candidate = candidate.substring(0, maxAutoLen - 1).trim() + "\u2026";
            }
        }
        if (candidate.length() > 1 && Character.isLowerCase(candidate.charAt(0))) {
            candidate = Character.toUpperCase(candidate.charAt(0)) + candidate.substring(1);
        }
        return candidate;
    }

    // currentTimeMillis alone collides when two prompts are saved within the same millisecond.
    private static String newPromptId() {
        return "aiw_" + UUID.randomUUID().toString();
    }

    public static List<SavedPrompt> readPrompts(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return Collections.emptyList();
        }
        try {
            return parsePromptsJson(prefs.getString(PREF_KEY_SAVED_PROMPTS, "[]"));
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    public static boolean writePrompts(Context context, List<SavedPrompt> prompts) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            String json = serializePromptsJson(prompts);
            return prefs.edit().putString(PREF_KEY_SAVED_PROMPTS, json).commit();
        } catch (Throwable err) {
            Log.w(TAG, "Failed to persist AI Write saved prompts", err);
            return false;
        }
    }

    public static boolean isInstructionSaved(Context context, String instruction) {
        String norm = normalizeInstruction(instruction);
        if (norm.isEmpty()) {
            return false;
        }
        for (SavedPrompt prompt : readPrompts(context)) {
            if (prompt.instruction.equalsIgnoreCase(norm)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Toggles saving an instruction directly from the AI Write input bar.
     *
     * @return {@code true} if the instruction is now saved, {@code false} if it was removed
     *         (or if the input was blank).
     */
    public static boolean toggleSaveInstruction(Context context, String instruction) {
        String norm = normalizeInstruction(instruction);
        if (norm.isEmpty()) {
            return false;
        }
        List<SavedPrompt> current = new ArrayList<SavedPrompt>(readPrompts(context));
        for (int i = 0; i < current.size(); i++) {
            if (current.get(i).instruction.equalsIgnoreCase(norm)) {
                current.remove(i);
                writePrompts(context, current);
                return false;
            }
        }
        String id = newPromptId();
        current.add(0, new SavedPrompt(id, deriveLabel(norm), norm));
        while (current.size() > MAX_SAVED_PROMPTS) {
            current.remove(current.size() - 1);
        }
        writePrompts(context, current);
        return true;
    }

    public static SavedPrompt upsertPrompt(
            Context context, String id, String label, String instruction) {
        return upsertPrompt(context, id, label, instruction, true);
    }

    public static SavedPrompt upsertPrompt(
            Context context,
            String id,
            String label,
            String instruction,
            boolean showInMainPanel) {
        String normInstr = normalizeInstruction(instruction);
        if (normInstr.isEmpty()) {
            return null;
        }
        String resolvedId = (id == null || id.trim().isEmpty()) ? newPromptId() : id.trim();
        SavedPrompt item = new SavedPrompt(resolvedId, label, normInstr, showInMainPanel);
        List<SavedPrompt> list = new ArrayList<SavedPrompt>(readPrompts(context));
        int replacedIndex = -1;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(resolvedId)) {
                list.set(i, item);
                replacedIndex = i;
                break;
            }
        }
        if (replacedIndex < 0) {
            // Avoid duplicate instructions when adding a brand new entry.
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).instruction.equalsIgnoreCase(normInstr)) {
                    list.set(i, item);
                    replacedIndex = i;
                    break;
                }
            }
        }
        if (replacedIndex < 0) {
            list.add(item);
        }
        while (list.size() > MAX_SAVED_PROMPTS) {
            list.remove(list.size() - 1);
        }
        writePrompts(context, list);
        return item;
    }

    public static boolean deletePrompt(Context context, String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        List<SavedPrompt> list = new ArrayList<SavedPrompt>(readPrompts(context));
        boolean removed = false;
        for (int i = list.size() - 1; i >= 0; i--) {
            if (list.get(i).id.equals(id.trim())) {
                list.remove(i);
                removed = true;
            }
        }
        if (removed) {
            writePrompts(context, list);
        }
        return removed;
    }

    public static boolean movePrompt(Context context, int fromIndex, int toIndex) {
        List<SavedPrompt> list = new ArrayList<SavedPrompt>(readPrompts(context));
        if (fromIndex < 0 || fromIndex >= list.size()
                || toIndex < 0 || toIndex >= list.size()
                || fromIndex == toIndex) {
            return false;
        }
        SavedPrompt item = list.remove(fromIndex);
        list.add(toIndex, item);
        return writePrompts(context, list);
    }

    public static List<SavedPrompt> readMainPanelPrompts(Context context) {
        List<SavedPrompt> all = readPrompts(context);
        if (all.isEmpty()) {
            return Collections.emptyList();
        }
        List<SavedPrompt> visible = new ArrayList<SavedPrompt>();
        for (SavedPrompt prompt : all) {
            if (prompt.showInMainPanel) {
                visible.add(prompt);
            }
        }
        return visible;
    }

    public static boolean setPromptInMainPanel(
            Context context, String id, boolean showInMainPanel) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        String target = id.trim();
        List<SavedPrompt> list = new ArrayList<SavedPrompt>(readPrompts(context));
        boolean changed = false;
        for (int i = 0; i < list.size(); i++) {
            SavedPrompt current = list.get(i);
            if (current.id.equals(target)) {
                if (current.showInMainPanel != showInMainPanel) {
                    list.set(i, new SavedPrompt(
                            current.id, current.label, current.instruction, showInMainPanel));
                    changed = true;
                }
                break;
            }
        }
        return !changed || writePrompts(context, list);
    }

    public static Set<String> readHiddenBuiltInStyles(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return Collections.emptySet();
        }
        try {
            return parseHiddenBuiltInStylesJson(
                    prefs.getString(PREF_KEY_HIDDEN_BUILTIN_STYLES, "[]"));
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    public static boolean writeHiddenBuiltInStyles(Context context, Set<String> hiddenKeys) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        try {
            String json = serializeHiddenBuiltInStylesJson(hiddenKeys);
            return prefs.edit().putString(PREF_KEY_HIDDEN_BUILTIN_STYLES, json).commit();
        } catch (Throwable err) {
            Log.w(TAG, "Failed to persist hidden AI Write built-in styles", err);
            return false;
        }
    }

    public static boolean isBuiltInStyleVisible(Context context, String styleKey) {
        String norm = normalizeStyleKey(styleKey);
        if (norm.isEmpty()) {
            return true;
        }
        return !readHiddenBuiltInStyles(context).contains(norm);
    }

    public static boolean setBuiltInStyleVisible(
            Context context, String styleKey, boolean visible) {
        String norm = normalizeStyleKey(styleKey);
        if (norm.isEmpty()) {
            return false;
        }
        Set<String> hidden = new LinkedHashSet<String>(readHiddenBuiltInStyles(context));
        if (visible) {
            hidden.remove(norm);
        } else {
            hidden.add(norm);
        }
        return writeHiddenBuiltInStyles(context, hidden);
    }

    public static boolean resetBuiltInStyles(Context context) {
        return writeHiddenBuiltInStyles(context, Collections.<String>emptySet());
    }

    public static String serializeHiddenBuiltInStylesJson(Set<String> hiddenKeys) {
        JSONArray array = new JSONArray();
        if (hiddenKeys != null) {
            Set<String> dedup = new LinkedHashSet<String>();
            for (String key : hiddenKeys) {
                String norm = normalizeStyleKey(key);
                if (!norm.isEmpty() && dedup.add(norm)) {
                    array.put(norm);
                }
            }
        }
        return array.toString();
    }

    public static Set<String> parseHiddenBuiltInStylesJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> result = new LinkedHashSet<String>();
        try {
            JSONArray array = new JSONArray(rawJson);
            for (int i = 0; i < array.length(); i++) {
                String norm = normalizeStyleKey(array.optString(i, ""));
                if (!norm.isEmpty()) {
                    result.add(norm);
                }
            }
        } catch (Throwable err) {
            Log.w(TAG, "Failed to parse hidden AI Write built-in styles JSON", err);
        }
        return result;
    }

    public static String readMainPanelPlacement(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return PLACEMENT_AFTER_FIRST;
        }
        return normalizePlacement(
                prefs.getString(PREF_KEY_MAIN_PANEL_PLACEMENT, PLACEMENT_AFTER_FIRST));
    }

    public static boolean writeMainPanelPlacement(Context context, String placement) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return false;
        }
        String normalized = normalizePlacement(placement);
        return prefs.edit().putString(PREF_KEY_MAIN_PANEL_PLACEMENT, normalized).commit();
    }

    public static String normalizePlacement(String placement) {
        if (PLACEMENT_FIRST.equals(placement)) {
            return PLACEMENT_FIRST;
        }
        if (PLACEMENT_AFTER_BUILTIN.equals(placement)) {
            return PLACEMENT_AFTER_BUILTIN;
        }
        return PLACEMENT_AFTER_FIRST;
    }

    public static String placementLabel(String placement) {
        String norm = normalizePlacement(placement);
        if (PLACEMENT_FIRST.equals(norm)) {
            return "First (auto-run #1 saved prompt)";
        }
        if (PLACEMENT_AFTER_BUILTIN.equals(norm)) {
            return "After built-in styles";
        }
        return "Right after default style";
    }

    public static String normalizeStyleKey(String styleKey) {
        if (styleKey == null) {
            return "";
        }
        return styleKey.trim().toLowerCase(Locale.ROOT);
    }

    public static String serializePromptsJson(List<SavedPrompt> prompts) {
        JSONArray array = new JSONArray();
        if (prompts != null) {
            Set<String> seenInstructions = new LinkedHashSet<String>();
            for (SavedPrompt prompt : prompts) {
                if (prompt == null || prompt.instruction.isEmpty()) {
                    continue;
                }
                String dedupKey = prompt.instruction.toLowerCase(Locale.ROOT);
                if (!seenInstructions.add(dedupKey)) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", prompt.id.isEmpty()
                            ? ("aiw_" + seenInstructions.size())
                            : prompt.id);
                    obj.put("label", prompt.displayLabel());
                    obj.put("instruction", prompt.instruction);
                    obj.put("showInMainPanel", prompt.showInMainPanel);
                    array.put(obj);
                    if (array.length() >= MAX_SAVED_PROMPTS) {
                        break;
                    }
                } catch (Throwable ignored) {
                    // Skip malformed item.
                }
            }
        }
        return array.toString();
    }

    public static List<SavedPrompt> parsePromptsJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<SavedPrompt> result = new ArrayList<SavedPrompt>();
        Set<String> seenInstructions = new LinkedHashSet<String>();
        try {
            JSONArray array = new JSONArray(rawJson);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String instruction = normalizeInstruction(obj.optString("instruction", ""));
                if (instruction.isEmpty()) {
                    continue;
                }
                String dedupKey = instruction.toLowerCase(Locale.ROOT);
                if (!seenInstructions.add(dedupKey)) {
                    continue;
                }
                String id = obj.optString("id", "").trim();
                if (id.isEmpty()) {
                    id = "aiw_" + (i + 1);
                }
                String label = obj.optString("label", "");
                boolean showInMainPanel = obj.optBoolean("showInMainPanel", true);
                result.add(new SavedPrompt(id, label, instruction, showInMainPanel));
                if (result.size() >= MAX_SAVED_PROMPTS) {
                    break;
                }
            }
        } catch (Throwable err) {
            Log.w(TAG, "Failed to parse AI Write saved prompts JSON", err);
        }
        return result;
    }

    // =========================================================================
    // Writing Tools V2 "Describe your edit" server prompt & response repair
    // =========================================================================

    /**
     * Built-in v9/v10 conversational rewrite prompts end with
     * {@code <INSTRUCTION>...</INSTRUCTION>\n---} without a trailing {@code Your output:} cue.
     * On {@code composer_stylization_base}, omitting that cue causes the model to echo the prompt
     * or start a new {@code <EXAMPLE>} block instead of emitting {@code <DRAFT>...</DRAFT>}.
     */
    public static String prepareServerPrompt(String prompt) {
        if (prompt == null || !RamblerFlagRuntime.isWritingToolsPromptFixEnabled()) {
            return prompt;
        }
        return repairPromptText(prompt);
    }

    static String repairPromptText(String prompt) {
        if (prompt == null || prompt.isEmpty()) {
            return prompt;
        }
        if (!prompt.contains("<INSTRUCTION>")) {
            return prompt;
        }
        String trimmedEnd = stripTrailingWhitespace(prompt);
        if (trimmedEnd.endsWith("Your output:")) {
            return prompt;
        }
        if (trimmedEnd.endsWith("---")) {
            return trimmedEnd + "\nYour output:\n";
        }
        return prompt;
    }

    /**
     * Ensures Gboard Server {@code PROMPT} requests use {@code composer_stylization_base}
     * instead of an empty string or the non-stylization config identifier.
     */
    public static String normalizeServerPromptModel(String modelVersion) {
        if (!RamblerFlagRuntime.isWritingToolsPromptFixEnabled()) {
            return modelVersion;
        }
        return repairModelVersion(modelVersion);
    }

    static String repairModelVersion(String modelVersion) {
        if (modelVersion == null) {
            return DEFAULT_SERVER_MODEL_VERSION;
        }
        String trimmed = modelVersion.trim();
        if (trimmed.isEmpty() || BROKEN_CONFIG_MODEL_VERSION.equals(trimmed)) {
            return DEFAULT_SERVER_MODEL_VERSION;
        }
        return modelVersion;
    }

    /**
     * Fallback draft extractor when native {@code nativeParseResponseDrafts} returns empty
     * (for instance, when the server truncates before closing {@code </DRAFT>} or appends
     * extra trailing text after {@code </DRAFT>}).
     */
    public static String[] recoverParsedDrafts(String rawResponse, String[] nativeParsed) {
        if (nativeParsed != null && nativeParsed.length > 0) {
            return nativeParsed;
        }
        if (!RamblerFlagRuntime.isWritingToolsPromptFixEnabled()) {
            return nativeParsed;
        }
        String[] recovered = extractDraftsFromResponse(rawResponse);
        return recovered.length > 0 ? recovered : nativeParsed;
    }

    static String[] extractDraftsFromResponse(String rawResponse) {
        if (rawResponse == null || rawResponse.isEmpty()) {
            return new String[0];
        }
        LinkedHashSet<String> drafts = new LinkedHashSet<String>();
        Matcher closed = CLOSED_DRAFT_PATTERN.matcher(rawResponse);
        while (closed.find()) {
            String candidate = closed.group(1);
            if (candidate != null) {
                String cleaned = candidate.trim();
                if (!cleaned.isEmpty()) {
                    drafts.add(cleaned);
                }
            }
        }
        if (drafts.isEmpty()) {
            Matcher open = OPEN_DRAFT_PATTERN.matcher(rawResponse);
            while (open.find()) {
                String candidate = open.group(1);
                if (candidate != null) {
                    String cleaned = candidate.trim();
                    if (!cleaned.isEmpty()) {
                        drafts.add(cleaned);
                    }
                }
            }
        }
        return drafts.toArray(new String[0]);
    }

    private static String stripTrailingWhitespace(String value) {
        int end = value.length();
        while (end > 0 && Character.isWhitespace(value.charAt(end - 1))) {
            end--;
        }
        return value.substring(0, end);
    }
}
