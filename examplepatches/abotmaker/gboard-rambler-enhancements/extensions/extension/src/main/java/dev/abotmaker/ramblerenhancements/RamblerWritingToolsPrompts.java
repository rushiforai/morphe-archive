package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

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
    public static final int MAX_INSTRUCTION_LENGTH = 8000;
    /** Longer ones are worth a note: they make every edit slower and use more of a free limit. */
    static final int LONG_INSTRUCTION_LENGTH = 1000;

    /** "Describe your edit" looks for a match on each key press, so the list is read only once. */
    private static volatile ParsedPrompts lastParsed;

    /** Not a record: those need a helper class that the build leaves out, so they crash on phones. */
    private static final class ParsedPrompts {
        final String json;
        final List<SavedPrompt> prompts;

        ParsedPrompts(String json, List<SavedPrompt> prompts) {
            this.json = json;
            this.prompts = prompts;
        }
    }

    public static final class BuiltInStyle {
        public final String key;
        public final String label;
        public final String summary;
        final int labelResId;
        final int summaryResId;

        BuiltInStyle(String key, String label, String summary, int labelResId, int summaryResId) {
            this.key = key;
            this.label = label;
            this.summary = summary;
            this.labelResId = labelResId;
            this.summaryResId = summaryResId;
        }

        public String displayLabel(Context context) {
            return RamblerText.get(context, labelResId);
        }

        public String displaySummary(Context context) {
            return RamblerText.get(context, summaryResId);
        }
    }

    public static final List<BuiltInStyle> BUILT_IN_STYLES;

    static {
        List<BuiltInStyle> styles = new ArrayList<BuiltInStyle>();
        styles.add(new BuiltInStyle("proofread", "Proofread", "Fix grammar and spelling",
                R.string.rambler_wt_style_proofread_label, R.string.rambler_wt_style_proofread_summary));
        styles.add(new BuiltInStyle("rephrase", "Rephrase", "Rewrite with fresh wording",
                R.string.rambler_wt_style_rephrase_label, R.string.rambler_wt_style_rephrase_summary));
        styles.add(new BuiltInStyle("professional", "Professional", "Formal, work-ready tone",
                R.string.rambler_wt_style_professional_label, R.string.rambler_wt_style_professional_summary));
        styles.add(new BuiltInStyle("friendly", "Friendly", "Warm and casual tone",
                R.string.rambler_wt_style_friendly_label, R.string.rambler_wt_style_friendly_summary));
        styles.add(new BuiltInStyle("emojify", "Emojify", "Add expressive emojis",
                R.string.rambler_wt_style_emojify_label, R.string.rambler_wt_style_emojify_summary));
        styles.add(new BuiltInStyle("elaborate", "Elaborate", "Expand with more detail",
                R.string.rambler_wt_style_elaborate_label, R.string.rambler_wt_style_elaborate_summary));
        styles.add(new BuiltInStyle("shorten", "Shorten", "Condense into fewer words",
                R.string.rambler_wt_style_shorten_label, R.string.rambler_wt_style_shorten_summary));
        styles.add(new BuiltInStyle("image", "Image", "Image style (when available)",
                R.string.rambler_wt_style_image_label, R.string.rambler_wt_style_image_summary));
        BUILT_IN_STYLES = Collections.unmodifiableList(styles);
    }

    public static final String DEFAULT_SERVER_MODEL_VERSION = "composer_stylization_base";
    private static final String BROKEN_CONFIG_MODEL_VERSION = "202504090000_writing_tools_config";
    private static final String V10_PROMPT_PREFIX = "# Your Mission\n";
    private static final String V10_REQUEST_MARKER =
            "\n---\n## User's Current Request: Context Information\n";
    // Gboard's built-in v9/v10 template has ~6,984 chars of boilerplate before any user text,
    // which pushes medium drafts past composer_stylization_base's ~2K-token context window.
    // This compact header preserves the exact v10 XML output contract (<INSTRUCTION_CLASS> +
    // <DRAFT>) and concrete few-shot examples in ~1,500 chars (~5,500 chars of extra headroom).
    private static final String COMPACT_V10_HEADER =
            "# Mission\n"
                    + "You are Gboard Writing Tools. Follow the user's <INSTRUCTION> to write, edit, or translate <CURRENT_DRAFT>. Never chat or explain.\n"
                    + "\n"
                    + "# Rules\n"
                    + "* Execute <INSTRUCTION> on <CURRENT_DRAFT>: edit, rephrase, change tone, format, shorten, expand, translate into the requested language, or draft new text if <CURRENT_DRAFT> is empty.\n"
                    + "* When <INSTRUCTION> asks to translate or write in another language, write the entire <DRAFT> in that target language.\n"
                    + "* Preserve the core meaning and facts of <CURRENT_DRAFT> unless <INSTRUCTION> asks to change them.\n"
                    + "* Output ONLY these two XML tags and nothing else (never repeat <CONTEXT>, <CURRENT_DRAFT>, <INSTRUCTION>, or <EXAMPLE>):\n"
                    + "<INSTRUCTION_CLASS>COMPOSITION|MODIFICATION|USER_COMPOSED</INSTRUCTION_CLASS>\n"
                    + "<DRAFT>your result here</DRAFT>\n"
                    + "\n"
                    + "## Examples\n"
                    + "<EXAMPLE>\n"
                    + "<CONTEXT>\n"
                    + "<CURRENT_DRAFT>\n"
                    + "Hi, I think the best way forward is to probably perform both of the repairs you mentioned the other day. Please let me know what you think.\n"
                    + "</CURRENT_DRAFT>\n"
                    + "</CONTEXT>\n"
                    + "<INSTRUCTION>Make it more concise.</INSTRUCTION>\n"
                    + "Your output:\n"
                    + "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                    + "<DRAFT>I'd like to go ahead with both repairs. What do you think?</DRAFT>\n"
                    + "</EXAMPLE>\n"
                    + "\n"
                    + "<EXAMPLE>\n"
                    + "<CONTEXT>\n"
                    + "<CURRENT_DRAFT>\n"
                    + "Sorry I missed your call earlier, I was in a meeting and can talk tomorrow.\n"
                    + "</CURRENT_DRAFT>\n"
                    + "</CONTEXT>\n"
                    + "<INSTRUCTION>Translate to Spanish</INSTRUCTION>\n"
                    + "Your output:\n"
                    + "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                    + "<DRAFT>Perd\u00f3n por no contestar tu llamada antes, estaba en una reuni\u00f3n y puedo hablar ma\u00f1ana.</DRAFT>\n"
                    + "</EXAMPLE>\n"
                    + "\n"
                    + "<EXAMPLE>\n"
                    + "<CONTEXT>\n"
                    + "<CURRENT_DRAFT>\n"
                    + "</CURRENT_DRAFT>\n"
                    + "</CONTEXT>\n"
                    + "<INSTRUCTION>write a text to Jon saying I'll be there in five minutes</INSTRUCTION>\n"
                    + "Your output:\n"
                    + "<INSTRUCTION_CLASS>COMPOSITION</INSTRUCTION_CLASS>\n"
                    + "<DRAFT>Hi Jon, I'm on my way and will be there in 5 minutes!</DRAFT>\n"
                    + "</EXAMPLE>";

    private static final Pattern RESPONSE_CONTAMINATION_PATTERN = Pattern.compile(
            "</?(?:EXAMPLE|CONTEXT|CURRENT_DRAFT|INSTRUCTION)\\b|^## (?:Examples|User's Current Request:)",
            Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
    private static final Pattern EXAMPLE_BLOCK_PATTERN = Pattern.compile(
            "<EXAMPLE\\b[^>]*>.*?(?:</EXAMPLE>|$)",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern ECHOED_INPUT_BLOCK_PATTERN = Pattern.compile(
            "<(CONTEXT|CURRENT_DRAFT|CONVERSATION_HISTORY|PREVIOUS_AI_DRAFTS|PREVIOUS_INSTRUCTIONS|RELATED_TEXT|SAVED_INFORMATION|INSTRUCTION)\\b[^>]*>.*?</\\1>",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern TRAILING_SECTION_PATTERN = Pattern.compile(
            "(?:^|\\r?\\n)## (?:Examples|User's Current Request:)\\b.*$",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern RESIDUAL_TEMPLATE_TAG_PATTERN = Pattern.compile(
            "</?(?:DRAFT|INSTRUCTION_CLASS|SUGGESTED_INSTRUCTION|EXAMPLE|CONTEXT|CURRENT_DRAFT|INSTRUCTION)\\b[^>]*>",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern REQUEST_CONTEXT_TAG_PATTERN = Pattern.compile(
            "<CONTEXT\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern REQUEST_INSTRUCTION_TAG_PATTERN = Pattern.compile(
            "<INSTRUCTION\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CLOSED_DRAFT_PATTERN = Pattern.compile(
            "<DRAFT>\\s*(.*?)\\s*</DRAFT>",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern INSTRUCTION_CLASS_BLOCK_PATTERN = Pattern.compile(
            "^\\s*(?:Your output:\\s*)?(?:<INSTRUCTION_CLASS\\b[^>]*>.*?</INSTRUCTION_CLASS>\\s*)?",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern REFUSAL_PREFIX_PATTERN = Pattern.compile(
            "^(?:I\\s+(?:cannot|can't|am unable to|apologize)|I(?:'m|\\s+am)\\s+sorry\\b|Sorry,\\s+I\\s+(?:can't|cannot)|As an AI\\b|Sure,\\s+here(?:'s| is)\\b)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern OPEN_DRAFT_PATTERN = Pattern.compile(
            "<DRAFT>\\s*(.+?)(?=\\s*(?:</DRAFT>|<DRAFT>|<EXAMPLE>|</EXAMPLE>|<INSTRUCTION_CLASS>|<SUGGESTED_INSTRUCTION>|---\\s*$|$))",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern INSTRUCTION_CLASS_TAG_PATTERN = Pattern.compile(
            "<INSTRUCTION_CLASS\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern OPEN_DRAFT_TAG_PATTERN = Pattern.compile(
            "<DRAFT\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CLOSE_DRAFT_TAG_PATTERN = Pattern.compile(
            "</DRAFT\\s*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern EXAMPLE_TAG_PATTERN = Pattern.compile(
            "<EXAMPLE\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern CONTEXT_TAG_PATTERN = Pattern.compile(
            "<(?:CONTEXT|CURRENT_DRAFT|INSTRUCTION)\\b", Pattern.CASE_INSENSITIVE);

    public static final class SavedPrompt {
        public final String id;
        public final String label;
        public final String instruction;
        public final boolean showInMainPanel;
        /** AI service for this prompt; empty for the usual one. */
        public final String service;

        public SavedPrompt(String id, String label, String instruction) {
            this(id, label, instruction, true);
        }

        public SavedPrompt(
                String id, String label, String instruction, boolean showInMainPanel) {
            this(id, label, instruction, showInMainPanel, "");
        }

        public SavedPrompt(
                String id,
                String label,
                String instruction,
                boolean showInMainPanel,
                String service) {
            this.service = RamblerWritingToolsByokClient.normalizeServiceId(service);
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
        final int labelResId;
        final int instructionResId;

        StarterTemplate(String label, String instruction, int labelResId, int instructionResId) {
            this.label = label;
            this.instruction = instruction;
            this.labelResId = labelResId;
            this.instructionResId = instructionResId;
        }

        public String displayLabel(Context context) {
            return RamblerText.get(context, labelResId);
        }

        public String displayInstruction(Context context) {
            return RamblerText.get(context, instructionResId);
        }
    }

    public static final List<StarterTemplate> STARTER_TEMPLATES;

    static {
        List<StarterTemplate> templates = new ArrayList<StarterTemplate>();
        templates.add(new StarterTemplate(
                "Fix grammar",
                "Fix grammar, spelling, and awkward phrasing while keeping my natural tone.",
                R.string.rambler_wt_starter_fix_grammar_label,
                R.string.rambler_wt_starter_fix_grammar_instr));
        templates.add(new StarterTemplate(
                "Make concise",
                "Make this shorter and clearer without losing any key information.",
                R.string.rambler_wt_starter_concise_label,
                R.string.rambler_wt_starter_concise_instr));
        templates.add(new StarterTemplate(
                "Professional",
                "Rewrite in a clear, polite, and professional tone.",
                R.string.rambler_wt_starter_professional_label,
                R.string.rambler_wt_starter_professional_instr));
        templates.add(new StarterTemplate(
                "Casual & friendly",
                "Rewrite in a warm, casual, and friendly tone.",
                R.string.rambler_wt_starter_casual_label,
                R.string.rambler_wt_starter_casual_instr));
        templates.add(new StarterTemplate(
                "Bullet points",
                "Reorganize this into concise, easy-to-scan bullet points.",
                R.string.rambler_wt_starter_bullets_label,
                R.string.rambler_wt_starter_bullets_instr));
        templates.add(new StarterTemplate(
                "Translate to English",
                "Translate this into natural, fluent English preserving the exact meaning.",
                R.string.rambler_wt_starter_translate_en_label,
                R.string.rambler_wt_starter_translate_en_instr));
        templates.add(new StarterTemplate(
                "Translate to French",
                "Translate this into natural, fluent French preserving the exact meaning.",
                R.string.rambler_wt_starter_translate_fr_label,
                R.string.rambler_wt_starter_translate_fr_instr));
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
        List<SavedPrompt> prompts = readPromptsOrNull(context);
        return prompts == null ? Collections.<SavedPrompt>emptyList() : prompts;
    }

    /** Null when they can't be read. Saving over them would then lose every prompt. */
    static List<SavedPrompt> readPromptsOrNull(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return null;
        }
        try {
            String json = prefs.getString(PREF_KEY_SAVED_PROMPTS, "[]");
            ParsedPrompts known = lastParsed;
            if (known == null || !known.json.equals(json)) {
                known = new ParsedPrompts(
                        json, Collections.unmodifiableList(parsePromptsJson(json)));
                lastParsed = known;
            }
            return known.prompts;
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to read AI Write saved prompts", err);
            return null;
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
            RamblerLog.w(TAG, "Failed to persist AI Write saved prompts", err);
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

    /** The AI service of the saved prompt with this instruction; empty for the usual one. */
    static String serviceForInstruction(Context context, String instruction) {
        String norm = normalizeInstruction(instruction);
        for (SavedPrompt prompt : readPrompts(context)) {
            if (prompt.instruction.equalsIgnoreCase(norm)) {
                return prompt.service;
            }
        }
        return "";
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
        List<SavedPrompt> stored = readPromptsOrNull(context);
        if (stored == null) {
            return false;
        }
        List<SavedPrompt> current = new ArrayList<SavedPrompt>(stored);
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
        return writePrompts(context, current);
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
        return upsertPrompt(context, id, label, instruction, showInMainPanel, "");
    }

    /** Returns null when nothing was saved. */
    public static SavedPrompt upsertPrompt(
            Context context,
            String id,
            String label,
            String instruction,
            boolean showInMainPanel,
            String service) {
        String normInstr = normalizeInstruction(instruction);
        if (normInstr.isEmpty()) {
            return null;
        }
        String resolvedId = (id == null || id.trim().isEmpty()) ? newPromptId() : id.trim();
        SavedPrompt item = new SavedPrompt(
                resolvedId, label, normInstr, showInMainPanel, service);
        List<SavedPrompt> stored = readPromptsOrNull(context);
        if (stored == null) {
            return null;
        }
        List<SavedPrompt> list = new ArrayList<SavedPrompt>(stored);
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
        return writePrompts(context, list) ? item : null;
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
                            current.id, current.label, current.instruction, showInMainPanel,
                            current.service));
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
            RamblerLog.w(TAG, "Failed to persist hidden AI Write built-in styles", err);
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
            RamblerLog.w(TAG, "Failed to parse hidden AI Write built-in styles JSON", err);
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
        return placementLabel(null, placement);
    }

    public static String placementLabel(Context context, String placement) {
        String norm = normalizePlacement(placement);
        if (PLACEMENT_FIRST.equals(norm)) {
            return RamblerText.get(context, R.string.rambler_wt_placement_first);
        }
        if (PLACEMENT_AFTER_BUILTIN.equals(norm)) {
            return RamblerText.get(context, R.string.rambler_wt_placement_after_builtin);
        }
        return RamblerText.get(context, R.string.rambler_wt_placement_after_first);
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
                    if (!prompt.service.isEmpty()) {
                        obj.put("service", prompt.service);
                    }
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
                result.add(new SavedPrompt(
                        id, label, instruction, showInMainPanel, obj.optString("service", "")));
                if (result.size() >= MAX_SAVED_PROMPTS) {
                    break;
                }
            }
        } catch (Throwable err) {
            RamblerLog.w(TAG, "Failed to parse AI Write saved prompts JSON", err);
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
        String working = compactV10TemplateIfMatched(prompt);
        String trimmedEnd = stripTrailingWhitespace(working);
        if (trimmedEnd.endsWith("Your output:")
                || trimmedEnd.endsWith("<DRAFT>")) {
            return working;
        }
        if (trimmedEnd.endsWith("---")) {
            String live = extractLiveRequestSection(working);
            String currentDraft = extractLastTagContent(live, "CURRENT_DRAFT");
            boolean hasDraft = currentDraft != null && !currentDraft.trim().isEmpty();
            if (!hasDraft) {
                String ctx = extractLastTagContent(live, "CONTEXT");
                hasDraft = ctx != null && !ctx.trim().isEmpty()
                        && !ctx.contains("<CURRENT_DRAFT>");
            }
            String cls = hasDraft ? "MODIFICATION" : "COMPOSITION";
            // Prefill <INSTRUCTION_CLASS> and <DRAFT> so composer_stylization_base starts
            // generating the rewritten text on token 1 instead of echoing <CONTEXT> and
            // burning its ~256-token output budget on long drafts.
            return trimmedEnd
                    + "\nYour output:\n<INSTRUCTION_CLASS>" + cls + "</INSTRUCTION_CLASS>\n<DRAFT>";
        }
        return working;
    }

    static String extractLiveRequestSection(String prompt) {
        if (prompt == null) {
            return "";
        }
        int requestIdx = prompt.indexOf(V10_REQUEST_MARKER);
        return requestIdx >= 0 ? prompt.substring(requestIdx) : prompt;
    }

    /**
     * Drops what was asked earlier from the live request, when its instruction is the given one.
     * Each saved prompt works on the original text, so one must not colour the next.
     */
    static String withoutEarlierInstructions(String prompt, String instruction) {
        if (prompt == null || instruction == null) {
            return prompt;
        }
        String live = extractLiveRequestSection(prompt);
        String current = extractLastTagContent(live, "INSTRUCTION");
        if (current == null || !current.trim().equals(instruction.trim())) {
            return prompt;
        }
        String cleaned = live;
        for (String tag : new String[] {"PREVIOUS_INSTRUCTIONS", "PREVIOUS_AI_DRAFTS"}) {
            String close = "</" + tag + ">";
            int end = cleaned.lastIndexOf(close);
            int start = end < 0 ? -1 : cleaned.lastIndexOf("<" + tag + ">", end);
            if (start >= 0) {
                cleaned = cleaned.substring(0, start) + cleaned.substring(end + close.length());
            }
        }
        return prompt.substring(0, prompt.length() - live.length()) + cleaned;
    }

    static String extractLastTagContent(String text, String tag) {
        if (text == null || tag == null || tag.isEmpty()) {
            return null;
        }
        String open = "<" + tag + ">";
        String close = "</" + tag + ">";
        int end = text.lastIndexOf(close);
        if (end < 0) {
            return null;
        }
        int start = text.lastIndexOf(open, end);
        if (start < 0) {
            return null;
        }
        return text.substring(start + open.length(), end);
    }

    private static String compactV10TemplateIfMatched(String prompt) {
        if (!prompt.startsWith(V10_PROMPT_PREFIX)
                || prompt.contains("<SUGGESTED_INSTRUCTION>")) {
            return prompt;
        }
        int requestIdx = prompt.indexOf(V10_REQUEST_MARKER);
        if (requestIdx <= V10_PROMPT_PREFIX.length()) {
            return prompt;
        }
        return COMPACT_V10_HEADER + prompt.substring(requestIdx);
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

    static final class RecoveryOutcome {
        final String[] drafts;
        final String path;

        RecoveryOutcome(String[] drafts, String path) {
            this.drafts = drafts;
            this.path = path;
        }
    }

    /**
     * Fallback draft extractor when native {@code nativeParseResponseDrafts} returns empty,
     * returns more than one draft (which Gboard's {@code hzf.apply()} rejects via
     * {@code size() != 1}), or when the server echoes prompt/example tags around the draft.
     */
    public static String[] recoverParsedDrafts(String rawResponse, String[] nativeParsed) {
        if (!RamblerFlagRuntime.isWritingToolsPromptFixEnabled()) {
            return nativeParsed;
        }
        return recoverParsedDraftsDetailed(rawResponse, nativeParsed).drafts;
    }

    static RecoveryOutcome recoverParsedDraftsDetailed(String rawResponse, String[] nativeParsed) {
        boolean hasContamination = rawResponse != null
                && RESPONSE_CONTAMINATION_PATTERN.matcher(rawResponse).find();

        // Gboard's conversational response handler requires exactly one draft (size() == 1);
        // passing through 2+ drafts causes the entire response to be discarded silently.
        if (!hasContamination && nativeParsed != null && nativeParsed.length > 0) {
            String firstValid = pickFirstValidDraft(nativeParsed);
            if (firstValid != null) {
                return new RecoveryOutcome(
                        new String[]{firstValid},
                        nativeParsed.length == 1 ? "native" : "native_dedup");
            }
        }

        return extractDraftOutcome(rawResponse);
    }

    static String[] extractDraftsFromResponse(String rawResponse) {
        return extractDraftOutcome(rawResponse).drafts;
    }

    private static RecoveryOutcome extractDraftOutcome(String rawResponse) {
        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            return new RecoveryOutcome(new String[0], "empty_raw");
        }
        String sanitized = stripEchoedSections(rawResponse);
        if (sanitized.trim().isEmpty()) {
            return new RecoveryOutcome(new String[0], "rejected_echo");
        }

        Matcher closed = CLOSED_DRAFT_PATTERN.matcher(sanitized);
        while (closed.find()) {
            String candidate = normalizeCandidateDraft(closed.group(1));
            if (candidate != null) {
                return new RecoveryOutcome(new String[]{candidate}, "closed_draft");
            }
        }

        // If the server replayed the prompt request without closing a <DRAFT> tag,
        // reject instead of accepting a truncated fragment that would poison CURRENT_DRAFT.
        if (REQUEST_CONTEXT_TAG_PATTERN.matcher(rawResponse).find()
                && REQUEST_INSTRUCTION_TAG_PATTERN.matcher(rawResponse).find()) {
            return new RecoveryOutcome(new String[0], "rejected_request_replay");
        }

        Matcher open = OPEN_DRAFT_PATTERN.matcher(sanitized);
        while (open.find()) {
            String candidate = normalizeCandidateDraft(open.group(1));
            if (candidate != null) {
                return new RecoveryOutcome(new String[]{candidate}, "open_draft");
            }
        }

        // Prefilled prompts already open <DRAFT>, so the model normally outputs:
        // "Rewritten text.</DRAFT>" (orphan close tag) or clean untagged text if it hits
        // composer_stylization_base's ~1,000-char output cap before closing </DRAFT>.
        Matcher closeOnly = CLOSE_DRAFT_TAG_PATTERN.matcher(sanitized);
        if (closeOnly.find()) {
            String beforeClose = stripLeadingOutputPrefix(sanitized.substring(0, closeOnly.start()));
            String candidate = normalizeCandidateDraft(beforeClose);
            if (candidate != null && !isLikelyRefusal(candidate)) {
                return new RecoveryOutcome(new String[]{candidate}, "prefill_close_draft");
            }
        }

        if (!RESPONSE_CONTAMINATION_PATTERN.matcher(rawResponse).find()
                && !rawResponse.contains("## Mission")
                && !rawResponse.contains("## Rules")) {
            String untagged = stripLeadingOutputPrefix(sanitized);
            String candidate = normalizeCandidateDraft(untagged);
            if (candidate != null && !isLikelyRefusal(candidate)) {
                return new RecoveryOutcome(new String[]{candidate}, "prefill_plain_draft");
            }
        }

        return new RecoveryOutcome(new String[0], "no_usable_draft");
    }

    private static String stripLeadingOutputPrefix(String text) {
        if (text == null) {
            return "";
        }
        return INSTRUCTION_CLASS_BLOCK_PATTERN.matcher(text).replaceFirst("").trim();
    }

    private static boolean isLikelyRefusal(String candidate) {
        return candidate != null && REFUSAL_PREFIX_PATTERN.matcher(candidate.trim()).find();
    }

    private static String pickFirstValidDraft(String[] nativeParsed) {
        for (String draft : nativeParsed) {
            String cleaned = normalizeCandidateDraft(draft);
            if (cleaned != null) {
                return cleaned;
            }
        }
        return null;
    }

    private static String stripEchoedSections(String rawResponse) {
        String s = EXAMPLE_BLOCK_PATTERN.matcher(rawResponse).replaceAll("\n");
        s = ECHOED_INPUT_BLOCK_PATTERN.matcher(s).replaceAll("\n");
        s = TRAILING_SECTION_PATTERN.matcher(s).replaceAll("");
        return s;
    }

    private static String normalizeCandidateDraft(String raw) {
        if (raw == null) {
            return null;
        }
        String cleaned = raw.trim();
        if (cleaned.isEmpty()) {
            return null;
        }
        if (RESIDUAL_TEMPLATE_TAG_PATTERN.matcher(cleaned).find()) {
            return null;
        }
        return cleaned;
    }

    static boolean repeatsInstruction(String candidate, String instruction) {
        if (candidate == null || instruction == null) {
            return false;
        }
        String normInstruction = stripTrailingPunctuation(instruction);
        if (normInstruction.isEmpty()) {
            return false;
        }
        String normCandidate = stripTrailingPunctuation(candidate);
        return normInstruction.equalsIgnoreCase(normCandidate);
    }

    private static String stripTrailingPunctuation(String value) {
        String trimmed = value.trim();
        int end = trimmed.length();
        while (end > 0) {
            char c = trimmed.charAt(end - 1);
            if (c == '.' || c == '!' || c == '?') {
                end--;
            } else {
                break;
            }
        }
        return trimmed.substring(0, end).trim();
    }

    /** Privacy-safe diagnostic summary: lengths and tag counts only, never user text. */
    static String describeResponseShape(
            String rawResponse, String[] nativeParsed, RecoveryOutcome outcome) {
        int rawLen = rawResponse == null ? -1 : rawResponse.length();
        int nativeCount = nativeParsed == null ? 0 : nativeParsed.length;
        int recoveredCount = outcome == null || outcome.drafts == null ? 0 : outcome.drafts.length;
        String path = outcome == null ? "none" : outcome.path;
        if (rawResponse == null) {
            return "rawLen=-1 native=" + nativeCount + " recovered=" + recoveredCount
                    + " path=" + path;
        }
        int ic = countMatches(INSTRUCTION_CLASS_TAG_PATTERN, rawResponse);
        int dOpen = countMatches(OPEN_DRAFT_TAG_PATTERN, rawResponse);
        int dClose = countMatches(CLOSE_DRAFT_TAG_PATTERN, rawResponse);
        int ex = countMatches(EXAMPLE_TAG_PATTERN, rawResponse);
        int ctx = countMatches(CONTEXT_TAG_PATTERN, rawResponse);
        return "rawLen=" + rawLen
                + " native=" + nativeCount
                + " recovered=" + recoveredCount
                + " path=" + path
                + " tags=[ic=" + ic
                + ",dOpen=" + dOpen
                + ",dClose=" + dClose
                + ",ex=" + ex
                + ",ctx=" + ctx + "]";
    }

    private static int countMatches(Pattern pattern, String input) {
        int count = 0;
        Matcher m = pattern.matcher(input);
        while (m.find()) {
            count++;
        }
        return count;
    }

    private static String stripTrailingWhitespace(String value) {
        int end = value.length();
        while (end > 0 && Character.isWhitespace(value.charAt(end - 1))) {
            end--;
        }
        return value.substring(0, end);
    }
}
