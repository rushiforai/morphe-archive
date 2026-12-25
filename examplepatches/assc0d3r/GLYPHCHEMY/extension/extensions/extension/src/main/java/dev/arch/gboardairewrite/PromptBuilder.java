package dev.arch.gboardairewrite;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure prompt formatting and response extraction compatible with Gboard's native
 * {@code composer_stylization_base} backend and {@code ConversationalRewritePrompterImpl}.
 */
public final class PromptBuilder {
    public static final int MAX_INPUT_CHARS = 5500;

    private static final String COMMON_EXAMPLES_AND_REQUEST_PREFIX =
            "<EXAMPLE>\n"
                    + "<CONTEXT>\n"
                    + "<CURRENT_DRAFT>\n"
                    + "Hey, can you shoot me the info ASAP? I wanna check it before noon.\n"
                    + "</CURRENT_DRAFT>\n"
                    + "</CONTEXT>\n"
                    + "<INSTRUCTION>Rephrase into natural British English.</INSTRUCTION>\n"
                    + "Your output:\n"
                    + "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                    + "<DRAFT>Hi there, could you please send over those details as soon as possible? I'd like to have a look before midday.</DRAFT>\n"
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
                    + "Running a bit late, see you soon.\n"
                    + "</CURRENT_DRAFT>\n"
                    + "</CONTEXT>\n"
                    + "<INSTRUCTION>Make it a bit longer.</INSTRUCTION>\n"
                    + "Your output:\n"
                    + "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                    + "<DRAFT>Hi, sorry for the delay—I'm running a few minutes behind schedule at the moment, so I'll be with you shortly.</DRAFT>\n"
                    + "</EXAMPLE>\n"
                    + "\n"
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
                    + "---\n"
                    + "## User's Current Request: Context Information\n";

    private static final String COMPACT_REPHRASE_HEADER =
            "# Mission\n"
                    + "You are Gboard Writing Tools. Strictly execute the user's <INSTRUCTION> on <CURRENT_DRAFT>. Never chat or explain.\n"
                    + "\n"
                    + "# Rules\n"
                    + "* Obey <INSTRUCTION> completely: expand/make longer, shorten, translate, mix in another language's words or tone (e.g. Spanish/British), change tone, or rephrase thoroughly as asked.\n"
                    + "* Never ignore length, language, or style requests in <INSTRUCTION>; if asked to use another language or expand, reflect that clearly in <DRAFT>.\n"
                    + "* Output ONLY these two XML tags and nothing else (never repeat <CONTEXT>, <CURRENT_DRAFT>, <INSTRUCTION>, or <EXAMPLE>):\n"
                    + "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                    + "<DRAFT>your result here</DRAFT>\n"
                    + "\n"
                    + "## Examples\n"
                    + COMMON_EXAMPLES_AND_REQUEST_PREFIX;

    private static final String COMPACT_BALANCED_HEADER =
            "# Mission\n"
                    + "You are Gboard Writing Tools. Follow the user's <INSTRUCTION> accurately on <CURRENT_DRAFT>. Never chat or explain.\n"
                    + "\n"
                    + "# Rules\n"
                    + "* Execute <INSTRUCTION> on <CURRENT_DRAFT>: edit, rephrase, expand, shorten, change tone/dialect, or translate/use words from the requested language.\n"
                    + "* Preserve the core meaning unless <INSTRUCTION> asks to expand, translate, or adapt tone.\n"
                    + "* Output ONLY these two XML tags and nothing else:\n"
                    + "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                    + "<DRAFT>your result here</DRAFT>\n"
                    + "\n"
                    + "## Examples\n"
                    + COMMON_EXAMPLES_AND_REQUEST_PREFIX;

    private static final String COMPACT_LIGHT_HEADER =
            "# Mission\n"
                    + "You are Gboard Writing Tools. Lightly apply <INSTRUCTION> to <CURRENT_DRAFT>. Never chat or explain.\n"
                    + "\n"
                    + "# Rules\n"
                    + "* Apply <INSTRUCTION> (spelling, grammar, tone, language, or length adjustment) while keeping wording close to <CURRENT_DRAFT> where possible.\n"
                    + "* Output ONLY these two XML tags and nothing else:\n"
                    + "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                    + "<DRAFT>your result here</DRAFT>\n"
                    + "\n"
                    + "## Examples\n"
                    + COMMON_EXAMPLES_AND_REQUEST_PREFIX;

    private static final Pattern RESPONSE_CONTAMINATION_PATTERN = Pattern.compile(
            "</?(?:EXAMPLE|CONTEXT|CURRENT_DRAFT|INSTRUCTION)\\b|^## (?:Examples|User's Current Request:)",
            Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
    private static final Pattern EXAMPLE_BLOCK_PATTERN = Pattern.compile(
            "<EXAMPLE\\b[^>]*>.*?(?:</EXAMPLE>|$)",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern ECHOED_INPUT_BLOCK_PATTERN = Pattern.compile(
            "<(CONTEXT|CURRENT_DRAFT|INSTRUCTION)\\b[^>]*>.*?</\\1>",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern TRAILING_SECTION_PATTERN = Pattern.compile(
            "(?:^|\\r?\\n)## (?:Examples|User's Current Request:)\\b.*$",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern RESIDUAL_TEMPLATE_TAG_PATTERN = Pattern.compile(
            "</?(?:DRAFT|INSTRUCTION_CLASS|SUGGESTED_INSTRUCTION|EXAMPLE|CONTEXT|CURRENT_DRAFT|INSTRUCTION)\\b[^>]*>",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern CLOSED_DRAFT_PATTERN = Pattern.compile(
            "<DRAFT>\\s*(.*?)\\s*</DRAFT>",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern OPEN_DRAFT_PATTERN = Pattern.compile(
            "<DRAFT>\\s*(.+?)(?=\\s*(?:</DRAFT>|<DRAFT>|<EXAMPLE>|</EXAMPLE>|<INSTRUCTION_CLASS>|---\\s*$|$))",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern CLOSE_DRAFT_TAG_PATTERN = Pattern.compile(
            "</DRAFT\\s*>", Pattern.CASE_INSENSITIVE);
    private static final Pattern INSTRUCTION_CLASS_BLOCK_PATTERN = Pattern.compile(
            "^\\s*(?:Your output:\\s*)?(?:<INSTRUCTION_CLASS\\b[^>]*>.*?</INSTRUCTION_CLASS>\\s*)?",
            Pattern.DOTALL | Pattern.CASE_INSENSITIVE);
    private static final Pattern REFUSAL_PREFIX_PATTERN = Pattern.compile(
            "^(?:I\\s+(?:cannot|can't|am unable to|apologize)|I(?:'m|\\s+am)\\s+sorry\\b|Sorry,\\s+I\\s+(?:can't|cannot)|As an AI\\b)",
            Pattern.CASE_INSENSITIVE);

    private PromptBuilder() {
    }

    public static String buildRewritePrompt(String currentText, String instruction) {
        return buildRewritePrompt(currentText, instruction, PromptConfigStore.STYLE_REPHRASE);
    }

    public static String buildRewritePrompt(
            String currentText, String instruction, String rewriteStyle) {
        String safeText = currentText == null ? "" : currentText;
        String safeInstruction = instruction == null ? "" : instruction.trim();
        String header;
        if (PromptConfigStore.STYLE_LIGHT.equals(rewriteStyle)) {
            header = COMPACT_LIGHT_HEADER;
        } else if (PromptConfigStore.STYLE_BALANCED.equals(rewriteStyle)) {
            header = COMPACT_BALANCED_HEADER;
        } else {
            header = COMPACT_REPHRASE_HEADER;
        }
        return header
                + "<CONTEXT>\n"
                + "<CURRENT_DRAFT>\n"
                + safeText + "\n"
                + "</CURRENT_DRAFT>\n"
                + "</CONTEXT>\n"
                + "<INSTRUCTION>" + safeInstruction + "</INSTRUCTION>\n"
                + "---\n"
                + "Your output:\n"
                + "<INSTRUCTION_CLASS>MODIFICATION</INSTRUCTION_CLASS>\n"
                + "<DRAFT>";
    }

    public static String extractRewrittenDraft(
            String rawResponse, String[] nativeParsed, String instruction) {
        boolean hasContamination = rawResponse != null
                && RESPONSE_CONTAMINATION_PATTERN.matcher(rawResponse).find();

        if (!hasContamination && nativeParsed != null && nativeParsed.length > 0) {
            for (String candidate : nativeParsed) {
                String cleaned = normalizeCandidate(candidate, instruction);
                if (cleaned != null) {
                    return cleaned;
                }
            }
        }

        if (rawResponse == null || rawResponse.trim().isEmpty()) {
            return null;
        }

        String sanitized = EXAMPLE_BLOCK_PATTERN.matcher(rawResponse).replaceAll("\n");
        sanitized = ECHOED_INPUT_BLOCK_PATTERN.matcher(sanitized).replaceAll("\n");
        sanitized = TRAILING_SECTION_PATTERN.matcher(sanitized).replaceAll("");
        if (sanitized.trim().isEmpty()) {
            return null;
        }

        Matcher closed = CLOSED_DRAFT_PATTERN.matcher(sanitized);
        while (closed.find()) {
            String candidate = normalizeCandidate(closed.group(1), instruction);
            if (candidate != null) {
                return candidate;
            }
        }

        Matcher open = OPEN_DRAFT_PATTERN.matcher(sanitized);
        while (open.find()) {
            String candidate = normalizeCandidate(open.group(1), instruction);
            if (candidate != null) {
                return candidate;
            }
        }

        Matcher closeOnly = CLOSE_DRAFT_TAG_PATTERN.matcher(sanitized);
        if (closeOnly.find()) {
            String beforeClose = stripLeadingOutputPrefix(sanitized.substring(0, closeOnly.start()));
            String candidate = normalizeCandidate(beforeClose, instruction);
            if (candidate != null && !isLikelyRefusal(candidate)) {
                return candidate;
            }
        }

        if (!RESPONSE_CONTAMINATION_PATTERN.matcher(rawResponse).find()
                && !rawResponse.contains("# Mission")
                && !rawResponse.contains("# Rules")) {
            String untagged = stripLeadingOutputPrefix(sanitized);
            String candidate = normalizeCandidate(untagged, instruction);
            if (candidate != null && !isLikelyRefusal(candidate)) {
                return candidate;
            }
        }

        return null;
    }

    private static String stripLeadingOutputPrefix(String text) {
        if (text == null) {
            return "";
        }
        return INSTRUCTION_CLASS_BLOCK_PATTERN.matcher(text).replaceFirst("").trim();
    }

    private static String normalizeCandidate(String raw, String instruction) {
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
        if (repeatsInstruction(cleaned, instruction)) {
            return null;
        }
        return cleaned;
    }

    private static boolean isLikelyRefusal(String candidate) {
        return candidate != null && REFUSAL_PREFIX_PATTERN.matcher(candidate.trim()).find();
    }

    private static boolean repeatsInstruction(String candidate, String instruction) {
        if (candidate == null || instruction == null) {
            return false;
        }
        String a = stripTrailingPunctuation(candidate);
        String b = stripTrailingPunctuation(instruction);
        return !b.isEmpty() && b.equalsIgnoreCase(a);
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
}
