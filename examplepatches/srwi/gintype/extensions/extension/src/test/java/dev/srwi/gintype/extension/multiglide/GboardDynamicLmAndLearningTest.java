package dev.srwi.gintype.extension.multiglide;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.util.List;
import org.junit.Test;

/**
 * Unit tests for Gboard DynamicLm protobuf iteration, filtering, and trie/bigram merging (MG-17).
 */
public class GboardDynamicLmAndLearningTest {

    @Test
    public void dynamicLmIterationParsesPaginatedNgramsAndMergesIntoCompactedTrie() {
        GboardDynamicLmReader.resetDiscoveredTokenFieldForTests();
        byte[] ngram1 = GboardDynamicLmReader.encodeNgramForTest("Turjo", "", 5, 1700000000L);
        byte[] ngram2 = GboardDynamicLmReader.encodeNgramForTest("Turjo", "hey there", 3, 1700000001L);
        byte[] invalidToken = GboardDynamicLmReader.encodeNgramForTest("<UNK>", "", 10, 1700000002L);
        byte[] tokenPage1 = new byte[] { 0x01, 0x02, 0x03, 0x04 };

        byte[] page1 = buildResponse(tokenPage1, ngram1, invalidToken);
        byte[] page2 = buildResponse(null, ngram2);

        final int[] calls = { 0 };
        final boolean[] closed = { false };
        GboardDynamicLmReader.NativeBridge fakeBridge = new GboardDynamicLmReader.NativeBridge() {
            @Override
            public boolean open(byte[] descriptorBytes) {
                return descriptorBytes != null && descriptorBytes.length > 0;
            }

            @Override
            public byte[] iterate(byte[] requestBytes) {
                calls[0]++;
                if (calls[0] == 1) return page1;
                if (calls[0] == 2) return page2;
                return null;
            }

            @Override
            public void close(byte[] descriptorBytes) {
                closed[0] = true;
            }
        };

        GboardDynamicLmReader.DynamicLmEntries result = GboardDynamicLmReader.readWithBridge(
                fakeBridge,
                "/tmp/userhistory.lm",
                GboardDynamicLmReader.LM_TYPE_USER_HISTORY,
                "en",
                "US");

        assertTrue("DynamicLm handle must be closed", closed[0]);
        assertEquals(2, calls[0]);
        assertEquals(2, result.entries.size());
        assertEquals("Turjo", result.entries.get(0).word);
        assertEquals(5, result.entries.get(0).count);
        assertEquals("hey there", result.entries.get(1).context);

        MultiGlideTrie trie = new MultiGlideTrie(1024);
        trie.insert("hello", 200, "hello", false);
        trie.compact();
        MultiGlideBigramTable bigrams = new MultiGlideBigramTable();

        int merged = GboardDynamicLmReader.mergeIntoPack(result, trie, bigrams, "en", false);
        trie.compact();

        assertEquals(2, merged);
        assertTrue("Learned word 'Turjo' must be present in trie", trie.lookupFrequency("turjo") >= 124);
        int node = trie.findNode("turjo");
        assertTrue(node > 0);
        List<MultiGlideTrie.WordForm> forms = trie.getWordForms(node);
        assertNotNull(forms);
        assertEquals("Turjo", forms.get(0).displayWord);
        assertTrue(forms.get(0).isProperNoun);
        assertTrue("Bigram 'there -> Turjo' should be recorded", bigrams.score("there", "Turjo") > 0f);
    }

    @Test
    public void dynamicLmIterationStopsOnRepeatedToken() {
        GboardDynamicLmReader.resetDiscoveredTokenFieldForTests();
        byte[] ngram = GboardDynamicLmReader.encodeNgramForTest("GinType", "", 2, 1L);
        byte[] stuckToken = new byte[] { 0x7F, 0x00, 0x11 };
        byte[] stuckPage = buildResponse(stuckToken, ngram);

        final int[] calls = { 0 };
        GboardDynamicLmReader.NativeBridge stuckBridge = new GboardDynamicLmReader.NativeBridge() {
            @Override
            public boolean open(byte[] descriptorBytes) {
                return true;
            }

            @Override
            public byte[] iterate(byte[] requestBytes) {
                calls[0]++;
                return stuckPage;
            }

            @Override
            public void close(byte[] descriptorBytes) {
            }
        };

        GboardDynamicLmReader.DynamicLmEntries result = GboardDynamicLmReader.readWithBridge(
                stuckBridge, "/tmp/userhistory.lm", GboardDynamicLmReader.LM_TYPE_USER_HISTORY, "en", "");
        assertEquals("Should probe candidate fields and stop without duplicating page 1", 1, result.entries.size());
        assertTrue(calls[0] >= 2);
    }

    @Test
    public void dynamicLmIterationAutoDiscoversTokenFieldNumber() {
        GboardDynamicLmReader.resetDiscoveredTokenFieldForTests();
        byte[] ngram1 = GboardDynamicLmReader.encodeNgramForTest("FirstWord", "", 3, 1L);
        byte[] ngram2 = GboardDynamicLmReader.encodeNgramForTest("Wensol", "", 4, 2L);
        byte[] token1 = new byte[] { 's', 'e', 'h', 'r' };
        byte[] page1 = buildResponse(token1, ngram1);
        byte[] page2 = buildResponse(null, ngram2);

        GboardDynamicLmReader.NativeBridge field3Bridge = new GboardDynamicLmReader.NativeBridge() {
            @Override
            public boolean open(byte[] descriptorBytes) {
                return true;
            }

            @Override
            public byte[] iterate(byte[] requestBytes) {
                // Only advance when token is sent in field 3 (tag = (3<<3)|2 = 0x1A).
                for (int i = 0; i < requestBytes.length; i++) {
                    if ((requestBytes[i] & 0xFF) == 0x1A) {
                        return page2;
                    }
                }
                return page1;
            }

            @Override
            public void close(byte[] descriptorBytes) {
            }
        };

        GboardDynamicLmReader.DynamicLmEntries result = GboardDynamicLmReader.readWithBridge(
                field3Bridge, "/tmp/userhistory.lm", GboardDynamicLmReader.LM_TYPE_USER_HISTORY, "de", "");
        assertEquals(2, result.entries.size());
        assertEquals("FirstWord", result.entries.get(0).word);
        assertEquals("Wensol", result.entries.get(1).word);
    }

    @Test
    public void isValidLearnedWordFiltersNoiseAndAllowsRealWords() {
        assertTrue(GboardDynamicLmReader.isValidLearnedWord("Turjo"));
        assertTrue(GboardDynamicLmReader.isValidLearnedWord("don't"));
        assertTrue(GboardDynamicLmReader.isValidLearnedWord("Rheinland-Pfalz"));
        assertTrue(GboardDynamicLmReader.isValidLearnedWord("Müller"));

        assertFalse(GboardDynamicLmReader.isValidLearnedWord(null));
        assertFalse(GboardDynamicLmReader.isValidLearnedWord("a"));
        assertFalse(GboardDynamicLmReader.isValidLearnedWord("<UNK>"));
        assertFalse(GboardDynamicLmReader.isValidLearnedWord("_prefix"));
        assertFalse(GboardDynamicLmReader.isValidLearnedWord("word123"));
        assertFalse(GboardDynamicLmReader.isValidLearnedWord("-hyphen"));
        assertFalse(GboardDynamicLmReader.isValidLearnedWord("hyphen-"));
    }

    private static byte[] buildResponse(byte[] token, byte[]... ngrams) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (token != null && token.length > 0) {
            writeBytesField(out, 1, token);
        }
        for (byte[] ng : ngrams) {
            writeBytesField(out, 2, ng);
        }
        return out.toByteArray();
    }

    private static void writeBytesField(ByteArrayOutputStream out, int fieldNum, byte[] bytes) {
        writeVarint(out, ((long) fieldNum << 3) | 2L);
        writeVarint(out, bytes.length);
        out.write(bytes, 0, bytes.length);
    }

    private static void writeVarint(ByteArrayOutputStream out, long value) {
        long v = value;
        while ((v & ~0x7FL) != 0L) {
            out.write((int) ((v & 0x7FL) | 0x80L));
            v >>>= 7;
        }
        out.write((int) v);
    }
}
