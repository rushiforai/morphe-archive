package io.github.sabopura.violatv.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 * What this app was patched with, from the ledger the patches wrote into Applied.json(): the Twitch
 * version, which features are in it, which were left out on this version and why, and the parts a feature
 * went in without ("<feature>.<part>" in the ledger). The ledger is ViolaTV's own small JSON, read here
 * without Android's JSON classes so plain JVM tests cover it.
 */
public final class Patched {
    private final boolean[] applied = new boolean[Features.COUNT];
    private final String[] skipped = new String[Features.COUNT];
    @SuppressWarnings("unchecked")
    private final Map<String, String>[] parts = new Map[Features.COUNT];
    private String twitch = "?";

    private Patched() {
    }

    public static Patched read() {
        return parse(Applied.json());
    }

    /** A ledger that does not parse shows no feature, rather than features that may not be there. */
    public static Patched parse(String json) {
        Patched patched = new Patched();
        try {
            Map<?, ?> ledger = (Map<?, ?>) new Reader(json).value();
            Map<?, ?> applied = (Map<?, ?>) ledger.get("applied");
            Map<?, ?> skipped = (Map<?, ?>) ledger.get("skipped");
            for (int feature = 0; feature < Features.COUNT; feature++) {
                patched.applied[feature] = applied.containsKey(Features.KEYS[feature]);
                patched.skipped[feature] = (String) skipped.get(Features.KEYS[feature]);
                for (Map.Entry<?, ?> left : skipped.entrySet()) {
                    String key = (String) left.getKey();
                    if (!key.startsWith(Features.KEYS[feature] + ".")) continue;
                    if (patched.parts[feature] == null) patched.parts[feature] = new LinkedHashMap<>();
                    patched.parts[feature].put(key.substring(Features.KEYS[feature].length() + 1), (String) left.getValue());
                }
            }
            patched.twitch = (String) ledger.get("twitch");
        } catch (RuntimeException malformed) {
            return new Patched();
        }
        return patched;
    }

    public String twitchVersion() {
        return twitch;
    }

    public boolean applied(int feature) {
        return applied[feature];
    }

    public boolean shown(int feature) {
        return applied[feature] || skipped[feature] != null;
    }

    public boolean skipped(int feature) {
        return skipped[feature] != null;
    }

    public String reason(int feature) {
        return skipped[feature];
    }

    /** The parts [feature] went in without on this Twitch, each with why: part to reason, in the ledger's order. */
    public Map<String, String> partsLeftOut(int feature) {
        return parts[feature] == null ? Collections.<String, String>emptyMap() : Collections.unmodifiableMap(parts[feature]);
    }

    public int skippedIn(int group) {
        int count = 0;
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Features.GROUP[feature] == group && skipped(feature)) count++;
        }
        return count;
    }

    public int skippedCount() {
        int count = 0;
        for (String reason : skipped) if (reason != null) count++;
        return count;
    }

    public int firstSkipped() {
        for (int feature = 0; feature < Features.COUNT; feature++) if (skipped(feature)) return feature;
        return -1;
    }

    public int appliedCount() {
        int count = 0;
        for (boolean on : applied) if (on) count++;
        return count;
    }

    /** Reads the JSON the patches write: objects, arrays and strings. Anything else throws. */
    private static final class Reader {
        private final String text;
        private int at;

        Reader(String text) {
            this.text = text;
        }

        Object value() {
            char next = text.charAt(at);
            if (next == '{') return object();
            if (next == '[') return array();
            return string();
        }

        private Map<String, Object> object() {
            Map<String, Object> object = new LinkedHashMap<>();
            expect('{');
            while (text.charAt(at) != '}') {
                String key = string();
                expect(':');
                object.put(key, value());
                if (text.charAt(at) == ',') at++;
            }
            at++;
            return object;
        }

        private List<Object> array() {
            List<Object> array = new ArrayList<>();
            expect('[');
            while (text.charAt(at) != ']') {
                array.add(value());
                if (text.charAt(at) == ',') at++;
            }
            at++;
            return array;
        }

        private String string() {
            expect('"');
            StringBuilder value = new StringBuilder();
            for (char c = text.charAt(at++); c != '"'; c = text.charAt(at++)) {
                if (c != '\\') {
                    value.append(c);
                    continue;
                }
                char escaped = text.charAt(at++);
                if (escaped == 'u') {
                    value.append((char) Integer.parseInt(text.substring(at, at + 4), 16));
                    at += 4;
                } else value.append(escaped == 'n' ? '\n' : escaped);
            }
            return value.toString();
        }

        private void expect(char c) {
            if (text.charAt(at++) != c) throw new IllegalArgumentException("expected " + c + " at " + (at - 1));
        }
    }
}
