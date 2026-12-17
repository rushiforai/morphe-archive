/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.assistant;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class AssistantEmbeddingInputTest {
    @Test
    public void longDocumentStillIncludesTitleAndSettingsPathWithinNativeBudget() throws IOException {
        String title = "Dolby Atmos " + "音".repeat(200);
        String path = "Playback > Audio normalization";
        String description = "Normalize per-track loudness. " + "!.".repeat(4000);

        String document = AssistantEmbeddingInput.document(title, path, description);

        assertTrue(document.startsWith("title: Dolby Atmos 音"));
        assertTrue(document.contains(" | text: Playback > Audio normalization. Normalize per-track loudness."));
        assertTrue(modifiedUtf8Length(document) <= AssistantEmbeddingInput.MAX_PROMPT_BYTES);
        assertFalse(document.endsWith(description));
    }

    @Test
    public void pastedSupplementaryCharactersNeverSplitAtJniBoundary() throws IOException {
        String query = AssistantEmbeddingInput.query("🎵".repeat(1000));
        String prefix = "task: search result | query: ";
        assertTrue(query.startsWith(prefix + "🎵"));
        String payload = query.substring(prefix.length());
        assertEquals("🎵".repeat(payload.codePointCount(0, payload.length())), payload);
        assertTrue(modifiedUtf8Length(query) <= AssistantEmbeddingInput.MAX_PROMPT_BYTES);
        assertTrue(AssistantEmbeddingInput.MAX_PROMPT_BYTES - modifiedUtf8Length(query) < 6);
    }

    @Test
    public void blankAndMalformedInputsDoNotBecomeSemanticQueries() {
        assertNull(AssistantEmbeddingInput.query("\t\n\0\uD800 \u00A0"));
        assertEquals("task: search result | query: audio video",
                AssistantEmbeddingInput.query(" \taudio\0\n\uDC00video\t"));
    }

    private static int modifiedUtf8Length(String value) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream writer = new DataOutputStream(bytes)) {
            writer.writeUTF(value);
        }
        return bytes.size() - Short.BYTES;
    }
}
