/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.assistant;

/** Builds EmbeddingGemma retrieval prompts within the LiteRT encoder's token budget. */
final class AssistantEmbeddingInput {
    static final int MAX_INPUT_TOKENS = 512;
    // Budget for byte-fallback tokenization, leaving room for normalization and model special tokens.
    static final int MAX_PROMPT_BYTES = 384;
    private static final int MAX_TITLE_BYTES = 112;
    private static final int MAX_PATH_BYTES = 96;
    private static final String DOCUMENT_PREFIX = "title: ";
    private static final String DOCUMENT_SEPARATOR = " | text: ";
    private static final String QUERY_PREFIX = "task: search result | query: ";

    private AssistantEmbeddingInput() {
    }

    static String document(String title, String path, String description) {
        StringBuilder input = new StringBuilder(DOCUMENT_PREFIX);
        int bytes = DOCUMENT_PREFIX.length() + append(input, title, MAX_TITLE_BYTES);
        input.append(DOCUMENT_SEPARATOR);
        bytes += DOCUMENT_SEPARATOR.length();

        int pathBytes = append(input, path, MAX_PATH_BYTES);
        if (pathBytes > 0) {
            input.append(". ");
            bytes += pathBytes + 2;
        }
        append(input, description, MAX_PROMPT_BYTES - bytes);
        return input.toString();
    }

    /** Returns null when the query contains no text for the model to embed. */
    static String query(String query) {
        StringBuilder input = new StringBuilder(QUERY_PREFIX);
        int bytes = append(input, query, MAX_PROMPT_BYTES - QUERY_PREFIX.length());
        return bytes == 0 ? null : input.toString();
    }

    private static int append(StringBuilder input, String value, int budget) {
        int bytes = 0;
        boolean spacePending = false;
        for (int offset = 0; offset < value.length(); ) {
            int codePoint = value.codePointAt(offset);
            offset += Character.charCount(codePoint);
            if (Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint)
                    || Character.isISOControl(codePoint)) {
                spacePending = bytes > 0;
                continue;
            }
            if (codePoint >= Character.MIN_SURROGATE && codePoint <= Character.MAX_SURROGATE) {
                continue;
            }

            int width = modifiedUtf8Bytes(codePoint);
            if (bytes + width + (spacePending ? 1 : 0) > budget) {
                break;
            }
            if (spacePending) {
                input.append(' ');
                bytes++;
                spacePending = false;
            }
            input.appendCodePoint(codePoint);
            bytes += width;
        }
        return bytes;
    }

    private static int modifiedUtf8Bytes(int codePoint) {
        if (codePoint < 0x80) return 1;
        if (codePoint < 0x800) return 2;
        // JNI modified UTF-8 represents a supplementary character as two 3-byte surrogate units.
        return codePoint < 0x10000 ? 3 : 6;
    }
}
