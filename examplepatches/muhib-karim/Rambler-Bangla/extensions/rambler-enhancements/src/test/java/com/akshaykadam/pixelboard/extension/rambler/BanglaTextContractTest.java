package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.Normalizer;
import java.util.*;
import org.junit.Test;

public final class BanglaTextContractTest {
    private static final String FIXTURE_REL_PATH = "tests/fixtures/bangla_text_contract.json";

    @SuppressWarnings("unchecked")
    @Test
    public void javaMatchesCanonicalBanglaTextContractFixture() throws Exception {
        File dir = new File(".").getAbsoluteFile();
        File rootFile = null;
        for (int i = 0; i < 8 && dir != null; i++, dir = dir.getParentFile()) {
            File f = new File(dir, FIXTURE_REL_PATH);
            if (f.isFile()) { rootFile = f; break; }
        }
        assertNotNull("Could not locate " + FIXTURE_REL_PATH, rootFile);

        Map<String, Object> root = (Map<String, Object>) new MiniJson(
                new String(Files.readAllBytes(rootFile.toPath()), StandardCharsets.UTF_8)).parseValue();
        Map<String, Object> spec = (Map<String, Object>) root.get("spec");
        List<Object> specHyphens = (List<Object>) spec.get("hyphens");
        assertEquals(7, specHyphens.size());
        for (Object h : specHyphens) {
            String s = (String) h;
            assertEquals(1, s.length());
            assertTrue(GboardRamblerPayloadCodec.isHyphen(s.charAt(0)));
        }
        Set<String> specSuffixes = new LinkedHashSet<>();
        for (Object o : (List<Object>) spec.get("joinable_case_suffixes")) specSuffixes.add((String) o);
        assertEquals(specSuffixes, GboardRamblerBanglaNormalizer.JOINABLE_CASE_SUFFIXES);

        List<Object> charPreds = (List<Object>) root.get("char_predicates");
        assertTrue(charPreds.size() >= 30);
        for (Object item : charPreds) {
            Map<String, Object> row = (Map<String, Object>) item;
            String cp = (String) row.get("codepoint"), chStr = (String) row.get("char");
            assertEquals("Char length mismatch for " + cp, 1, chStr.length());
            char ch = chStr.charAt(0);
            assertEquals(cp + " is_bengali", row.get("is_bengali"), GboardRamblerPayloadCodec.isBengali(ch));
            assertEquals(cp + " is_bengali_digit", row.get("is_bengali_digit"), GboardRamblerPayloadCodec.isBengaliDigit(ch));
            assertEquals(cp + " is_bengali_word_char", row.get("is_bengali_word_char"), GboardRamblerPayloadCodec.isBengaliWordChar(ch));
            assertEquals(cp + " is_hyphen", row.get("is_hyphen"), GboardRamblerPayloadCodec.isHyphen(ch));
        }

        List<Object> wfCases = (List<Object>) root.get("well_formed_cases");
        assertTrue(wfCases.size() >= 15);
        for (Object item : wfCases) {
            Map<String, Object> row = (Map<String, Object>) item;
            assertEquals("well_formed mismatch for " + row.get("id"),
                    ((Boolean) row.get("well_formed")).booleanValue(),
                    GboardRamblerPayloadCodec.isWellFormedBengali((String) row.get("text")));
        }

        GboardRamblerBanglaLexicon.loadBlockingForTesting();
        GboardRamblerBanglaLM.loadBlockingForTesting();
        List<Object> rnCases = (List<Object>) root.get("runtime_normalizer_cases");
        assertTrue(rnCases.size() >= 5);
        for (Object item : rnCases) {
            Map<String, Object> row = (Map<String, Object>) item;
            String id = (String) row.get("id"), actual = GboardRamblerBanglaNormalizer.normalize((String) row.get("input"), true);
            assertEquals("runtime normalizer mismatch for " + id, row.get("expected"), actual);
            assertTrue(Normalizer.isNormalized(actual, Normalizer.Form.NFC));
            assertTrue(GboardRamblerPayloadCodec.isWellFormedBengali(actual));
            assertEquals(actual, GboardRamblerBanglaNormalizer.normalize(actual, true));
        }
    }

    private static final class MiniJson {
        private final String s; private int pos;
        MiniJson(String s) { this.s = s; }
        Object parseValue() {
            ws(); char c = s.charAt(pos);
            if (c == '{') return obj(); if (c == '[') return arr(); if (c == '"') return str();
            if (c == 't') { pos += 4; return Boolean.TRUE; } if (c == 'f') { pos += 5; return Boolean.FALSE; } if (c == 'n') { pos += 4; return null; }
            int st = pos;
            while (pos < s.length() && "0123456789-+.eE".indexOf(s.charAt(pos)) >= 0) pos++;
            String n = s.substring(st, pos);
            return (n.indexOf('.') >= 0 || n.indexOf('e') >= 0 || n.indexOf('E') >= 0) ? Double.valueOf(n) : Long.valueOf(n);
        }
        private Map<String, Object> obj() {
            pos++; Map<String, Object> m = new LinkedHashMap<>(); ws();
            if (pos < s.length() && s.charAt(pos) == '}') { pos++; return m; }
            while (true) { ws(); String k = str(); ws(); pos++; m.put(k, parseValue()); ws(); if (s.charAt(pos++) == '}') return m; }
        }
        private List<Object> arr() {
            pos++; List<Object> l = new ArrayList<>(); ws();
            if (pos < s.length() && s.charAt(pos) == ']') { pos++; return l; }
            while (true) { l.add(parseValue()); ws(); if (s.charAt(pos++) == ']') return l; }
        }
        private String str() {
            pos++; StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++); if (c == '"') return sb.toString();
                if (c != '\\') { sb.append(c); continue; }
                char e = s.charAt(pos++);
                if (e == '"' || e == '\\' || e == '/') sb.append(e);
                else if (e == 'n') sb.append('\n'); else if (e == 'r') sb.append('\r'); else if (e == 't') sb.append('\t');
                else if (e == 'b') sb.append('\b'); else if (e == 'f') sb.append('\f');
                else if (e == 'u') { sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16)); pos += 4; }
            }
            throw new IllegalArgumentException("Unterminated string");
        }
        private void ws() { while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++; }
    }
}
