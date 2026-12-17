package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Cross-language single-authority verification against {@code tests/fixtures/bangla_text_contract.json}.
 *
 * <p>Asserts that Java's character predicates, grapheme well-formedness rules, hyphen/suffix
 * contract tables, and runtime normalizer stay in exact parity with the Python scorer contract.</p>
 */
public final class BanglaTextContractTest {

    private static final String FIXTURE_REL_PATH = "tests/fixtures/bangla_text_contract.json";

    @SuppressWarnings("unchecked")
    @Test
    public void javaMatchesCanonicalBanglaTextContractFixture() throws Exception {
        File repoRoot = findRepoRoot();
        assertNotNull("Could not locate repo root containing " + FIXTURE_REL_PATH, repoRoot);
        File fixtureFile = new File(repoRoot, FIXTURE_REL_PATH);
        assertTrue("Missing fixture: " + fixtureFile, fixtureFile.isFile());

        String rawJson = new String(Files.readAllBytes(fixtureFile.toPath()), StandardCharsets.UTF_8);
        Map<String, Object> root = (Map<String, Object>) new MiniJsonParser(rawJson).parseValue();

        // 1. Spec parity: hyphens & joinable case suffixes
        Map<String, Object> spec = (Map<String, Object>) root.get("spec");
        List<String> specHyphens = toStringList(spec.get("hyphens"));
        assertEquals(7, specHyphens.size());
        for (String h : specHyphens) {
            assertEquals("Expected length-1 hyphen", 1, h.length());
            assertTrue("isHyphen must accept spec hyphen " + Integer.toHexString(h.charAt(0)),
                    GboardRamblerPayloadCodec.isHyphen(h.charAt(0)));
        }

        Set<String> specSuffixes = new LinkedHashSet<>(toStringList(spec.get("joinable_case_suffixes")));
        assertEquals(
                "GboardRamblerBanglaNormalizer.JOINABLE_CASE_SUFFIXES drifted from bangla_text_contract.json",
                specSuffixes,
                GboardRamblerBanglaNormalizer.JOINABLE_CASE_SUFFIXES);

        // 2. Character predicate boundary matrix
        List<Object> charPredicates = (List<Object>) root.get("char_predicates");
        assertTrue("Expected >= 30 char predicate test points", charPredicates.size() >= 30);
        for (Object item : charPredicates) {
            Map<String, Object> row = (Map<String, Object>) item;
            String cp = (String) row.get("codepoint");
            String chStr = (String) row.get("char");
            assertEquals("Char length mismatch for " + cp, 1, chStr.length());
            char ch = chStr.charAt(0);
            assertEquals(cp + " is_bengali", row.get("is_bengali"),
                    GboardRamblerPayloadCodec.isBengali(ch));
            assertEquals(cp + " is_bengali_digit", row.get("is_bengali_digit"),
                    GboardRamblerPayloadCodec.isBengaliDigit(ch));
            assertEquals(cp + " is_bengali_word_char", row.get("is_bengali_word_char"),
                    GboardRamblerPayloadCodec.isBengaliWordChar(ch));
            assertEquals(cp + " is_hyphen", row.get("is_hyphen"),
                    GboardRamblerPayloadCodec.isHyphen(ch));
        }

        // 3. Grapheme well-formedness cases
        List<Object> wfCases = (List<Object>) root.get("well_formed_cases");
        assertTrue("Expected >= 15 well_formed_cases", wfCases.size() >= 15);
        for (Object item : wfCases) {
            Map<String, Object> row = (Map<String, Object>) item;
            String id = (String) row.get("id");
            String text = (String) row.get("text");
            boolean expected = ((Boolean) row.get("well_formed")).booleanValue();
            assertEquals("well_formed mismatch for " + id,
                    expected, GboardRamblerPayloadCodec.isWellFormedBengali(text));
        }

        // 4. Runtime normalizer golden cases (NFC, well-formed, idempotent)
        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        GboardRamblerBanglaLM.loadBlockingForTesting();
        List<Object> rnCases = (List<Object>) root.get("runtime_normalizer_cases");
        assertTrue("Expected >= 5 runtime_normalizer_cases", rnCases.size() >= 5);
        for (Object item : rnCases) {
            Map<String, Object> row = (Map<String, Object>) item;
            String id = (String) row.get("id");
            String input = (String) row.get("input");
            String expected = (String) row.get("expected");
            String actual = GboardRamblerBanglaNormalizer.normalize(input, true);
            assertEquals("runtime normalizer mismatch for " + id, expected, actual);
            assertTrue("runtime output must be NFC for " + id,
                    Normalizer.isNormalized(actual, Normalizer.Form.NFC));
            assertTrue("runtime output must be well-formed for " + id,
                    GboardRamblerPayloadCodec.isWellFormedBengali(actual));
            assertEquals("runtime normalizer must be idempotent for " + id,
                    actual, GboardRamblerBanglaNormalizer.normalize(actual, true));
        }
    }

    @SuppressWarnings("unchecked")
    private static List<String> toStringList(Object raw) {
        List<Object> list = (List<Object>) raw;
        List<String> out = new ArrayList<>(list.size());
        for (Object o : list) {
            out.add((String) o);
        }
        return out;
    }

    private static File findRepoRoot() {
        File dir = new File(".").getAbsoluteFile();
        for (int i = 0; i < 8 && dir != null; i++) {
            if (new File(dir, FIXTURE_REL_PATH).isFile()) {
                return dir;
            }
            dir = dir.getParentFile();
        }
        return null;
    }

    private static final class MiniJsonParser {
        private final String s;
        private int pos;

        MiniJsonParser(String s) {
            this.s = s;
        }

        Object parseValue() {
            skipWs();
            if (pos >= s.length()) {
                throw new IllegalArgumentException("Unexpected end of JSON");
            }
            char c = s.charAt(pos);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't') { pos += 4; return Boolean.TRUE; }
            if (c == 'f') { pos += 5; return Boolean.FALSE; }
            if (c == 'n') { pos += 4; return null; }
            int start = pos;
            while (pos < s.length()) {
                char ch = s.charAt(pos);
                if ((ch >= '0' && ch <= '9') || ch == '-' || ch == '+' || ch == '.' || ch == 'e' || ch == 'E') {
                    pos++;
                } else {
                    break;
                }
            }
            String num = s.substring(start, pos);
            return (num.indexOf('.') >= 0 || num.indexOf('e') >= 0 || num.indexOf('E') >= 0)
                    ? Double.valueOf(num) : Long.valueOf(num);
        }

        private Map<String, Object> parseObject() {
            pos++;
            Map<String, Object> map = new LinkedHashMap<>();
            skipWs();
            if (pos < s.length() && s.charAt(pos) == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWs();
                String key = parseString();
                skipWs();
                if (s.charAt(pos) != ':') throw new IllegalArgumentException("Expected ':' at " + pos);
                pos++;
                map.put(key, parseValue());
                skipWs();
                char c = s.charAt(pos++);
                if (c == '}') return map;
                if (c != ',') throw new IllegalArgumentException("Expected ',' or '}' at " + (pos - 1));
            }
        }

        private List<Object> parseArray() {
            pos++;
            List<Object> list = new ArrayList<>();
            skipWs();
            if (pos < s.length() && s.charAt(pos) == ']') {
                pos++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWs();
                char c = s.charAt(pos++);
                if (c == ']') return list;
                if (c != ',') throw new IllegalArgumentException("Expected ',' or ']' at " + (pos - 1));
            }
        }

        private String parseString() {
            if (s.charAt(pos++) != '"') throw new IllegalArgumentException("Expected '\"' at " + (pos - 1));
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    char esc = s.charAt(pos++);
                    if (esc == '"' || esc == '\\' || esc == '/') sb.append(esc);
                    else if (esc == 'n') sb.append('\n');
                    else if (esc == 'r') sb.append('\r');
                    else if (esc == 't') sb.append('\t');
                    else if (esc == 'b') sb.append('\b');
                    else if (esc == 'f') sb.append('\f');
                    else if (esc == 'u') {
                        sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated string");
        }

        private void skipWs() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
        }
    }
}
