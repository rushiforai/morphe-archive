package dev.jason.gboardpatches.extension.dictationcleaner;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class GboardDictationCleanerRuntimeTest {

    @Test
    public void removesFillersAndKeepsSentenceCapitalisation() {
        assertEquals("Hello there.",
                GboardDictationCleanerRuntime.cleanText("Um, hello there.", ""));
        assertEquals("This is fine.",
                GboardDictationCleanerRuntime.cleanText("This, uh, is fine.", ""));
    }

    @Test
    public void collapsesStutters() {
        assertEquals("I think so.",
                GboardDictationCleanerRuntime.cleanText("I I think so.", ""));
        assertEquals("Baby steps.",
                GboardDictationCleanerRuntime.cleanText("B-baby steps.", ""));
        assertEquals("The answer.",
                GboardDictationCleanerRuntime.cleanText("Th-the answer.", ""));
    }

    @Test
    public void keepsMeaningfulRepeats() {
        assertEquals("I had had enough.",
                GboardDictationCleanerRuntime.cleanText("I had had enough.", ""));
        assertEquals("The fact that that happened.",
                GboardDictationCleanerRuntime.cleanText("The fact that that happened.", ""));
    }

    @Test
    public void appendsCustomFillers() {
        assertEquals("Hello.",
                GboardDictationCleanerRuntime.cleanText("Righto, hello.", ", righto"));
    }

    @Test
    public void neverEmptiesAChunk() {
        assertEquals("Um.", GboardDictationCleanerRuntime.cleanText("Um.", ""));
        assertEquals("", GboardDictationCleanerRuntime.cleanText("", ""));
    }

    @Test
    public void preservesLeadingSpaceBetweenChunks() {
        assertEquals(" hello there",
                GboardDictationCleanerRuntime.cleanText(" um, hello there", ""));
    }

    @Test
    public void leavesCleanTextAlone() {
        String text = "A normal sentence, with punctuation.";
        assertEquals(text, GboardDictationCleanerRuntime.cleanText(text, ""));
    }
}
