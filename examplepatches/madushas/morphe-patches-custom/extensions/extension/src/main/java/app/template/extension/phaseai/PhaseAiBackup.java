package app.template.extension.phaseai;

import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Strict, bounded, schema-versioned settings JSON with exact per-key types and duplicate refusal. */
public final class PhaseAiBackup {
    public static final String FORMAT = "phase-ai-settings";
    public static final int SCHEMA = 1;
    public static final int MAX_BYTES = 16 * 1024;
    public static final int MAX_ENTRIES = 64;
    private static final int MAX_DEPTH = 4;

    private static final int MIN_POSITIVE_INT = 1;
    private static final int MAX_POSITIVE_INT = 1_000_000;

    private PhaseAiBackup() {
    }

    public static final class BackupException extends RuntimeException {
        BackupException(String message) {
            super(message);
        }

        BackupException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static String exportJson(Map<String, Object> values) {
        try {
            validateValues(values);
            JSONObject root = new JSONObject();
            root.put("format", FORMAT);
            root.put("schema", SCHEMA);
            root.put("settings", new JSONObject(values));
            String json = root.toString(2);
            checkSize(json);
            return json;
        } catch (JSONException failure) {
            throw new BackupException("Could not export settings", failure);
        }
    }

    public static Map<String, Object> importJson(String json) {
        if (json == null) throw new BackupException("Settings document is null");
        checkSize(json);
        Object parsed = new StrictJson(json).parse();
        if (!(parsed instanceof Map)) throw new BackupException("Settings root is not an object");
        Map<?, ?> root = (Map<?, ?>) parsed;
        Object format = root.get("format");
        if (!(format instanceof String) || !FORMAT.equals(format)) {
            throw new BackupException("Wrong settings format");
        }
        Object schema = root.get("schema");
        if (!(schema instanceof BigDecimal)) throw new BackupException("Schema is not an integer");
        BigDecimal schemaNumber = (BigDecimal) schema;
        try {
            if (schemaNumber.scale() != 0 || schemaNumber.intValueExact() != SCHEMA) {
                throw new BackupException("Unsupported settings schema");
            }
        } catch (ArithmeticException failure) {
            throw new BackupException("Schema is not an integer", failure);
        }
        Object rawSettings = root.get("settings");
        if (!(rawSettings instanceof Map)) throw new BackupException("Missing settings object");
        Map<String, Object> values = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : ((Map<?, ?>) rawSettings).entrySet()) {
            values.put((String) entry.getKey(), entry.getValue());
        }
        validateValues(values);
        return values;
    }

    private static void validateValues(Map<String, Object> values) {
        if (values.size() > MAX_ENTRIES) throw new BackupException("Too many settings entries");
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (PhaseAiSettings.isBooleanKey(key)) {
                if (!(value instanceof Boolean)) throw new BackupException(key + " must be Boolean");
                continue;
            }
            if (PhaseAiSettings.isIntKey(key)) {
                if (!isIntegerInRange(value)) {
                    throw new BackupException(key + " must be an integer between "
                            + MIN_POSITIVE_INT + " and " + MAX_POSITIVE_INT);
                }
                continue;
            }
            if (PhaseAiSettings.isEnumKey(key)) {
                if (!(value instanceof String)
                        || !PhaseAiSettings.allowedEnumValues(key).contains(value)) {
                    throw new BackupException("Unsupported value for " + key);
                }
                continue;
            }
            throw new BackupException("Unknown setting: " + key);
        }
    }

    private static boolean isIntegerInRange(Object value) {
        if (value instanceof Integer || value instanceof Long) {
            long number = ((Number) value).longValue();
            return number >= MIN_POSITIVE_INT && number <= MAX_POSITIVE_INT;
        }
        if (value instanceof BigDecimal) {
            BigDecimal number = (BigDecimal) value;
            try {
                if (number.scale() != 0) return false;
                int exact = number.intValueExact();
                return exact >= MIN_POSITIVE_INT && exact <= MAX_POSITIVE_INT;
            } catch (ArithmeticException failure) {
                return false;
            }
        }
        return false;
    }

    private static void checkSize(String json) {
        if (json.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new BackupException("Settings document exceeds 16 KiB");
        }
    }

    /** Strict RFC-style parser: no comments, single quotes, unquoted keys, duplicates, or trailing input. */
    private static final class StrictJson {
        private final String input;
        private int index;

        StrictJson(String input) {
            this.input = input;
        }

        Object parse() {
            Object value = parseValue(1);
            skipWhitespace();
            if (index != input.length()) throw error("Trailing JSON content");
            return value;
        }

        private Object parseValue(int depth) {
            if (depth > MAX_DEPTH) throw error("JSON nesting is too deep");
            skipWhitespace();
            if (index >= input.length()) throw error("Missing JSON value");
            char c = input.charAt(index);
            if (c == '{') return parseObject(depth);
            if (c == '[') return parseArray(depth);
            if (c == '"') return parseString();
            if (c == 't') return literal("true", Boolean.TRUE);
            if (c == 'f') return literal("false", Boolean.FALSE);
            if (c == 'n') return literal("null", null);
            return parseNumber();
        }

        private Map<String, Object> parseObject(int depth) {
            index++;
            Map<String, Object> values = new LinkedHashMap<>();
            skipWhitespace();
            if (consume('}')) return values;
            while (true) {
                skipWhitespace();
                if (index >= input.length() || input.charAt(index) != '"') {
                    throw error("Object keys must be double-quoted strings");
                }
                String key = parseString();
                if (values.containsKey(key)) throw error("Duplicate setting key: " + key);
                expect(':');
                values.put(key, parseValue(depth + 1));
                skipWhitespace();
                if (consume('}')) return values;
                expect(',');
            }
        }

        private List<Object> parseArray(int depth) {
            index++;
            List<Object> values = new ArrayList<>();
            skipWhitespace();
            if (consume(']')) return values;
            while (true) {
                values.add(parseValue(depth + 1));
                skipWhitespace();
                if (consume(']')) return values;
                expect(',');
            }
        }

        private String parseString() {
            index++;
            StringBuilder value = new StringBuilder();
            while (index < input.length()) {
                char c = input.charAt(index++);
                if (c == '"') return value.toString();
                if (c < 0x20) throw error("Unescaped control character in string");
                if (c != '\\') {
                    value.append(c);
                    continue;
                }
                if (index >= input.length()) throw error("Unterminated escape");
                char escaped = input.charAt(index++);
                switch (escaped) {
                    case '"': value.append('"'); break;
                    case '\\': value.append('\\'); break;
                    case '/': value.append('/'); break;
                    case 'b': value.append('\b'); break;
                    case 'f': value.append('\f'); break;
                    case 'n': value.append('\n'); break;
                    case 'r': value.append('\r'); break;
                    case 't': value.append('\t'); break;
                    case 'u':
                        if (index + 4 > input.length()) throw error("Short Unicode escape");
                        try {
                            value.append((char) Integer.parseInt(input.substring(index, index + 4), 16));
                        } catch (NumberFormatException failure) {
                            throw error("Invalid Unicode escape");
                        }
                        index += 4;
                        break;
                    default: throw error("Invalid string escape");
                }
            }
            throw error("Unterminated string");
        }

        private Object literal(String token, Object value) {
            if (!input.regionMatches(index, token, 0, token.length())) throw error("Invalid literal");
            index += token.length();
            return value;
        }

        private BigDecimal parseNumber() {
            int start = index;
            if (index < input.length() && input.charAt(index) == '-') index++;
            if (index >= input.length()) throw error("Invalid number");
            if (input.charAt(index) == '0') {
                index++;
            } else {
                if (!isDigit(input.charAt(index))) throw error("Invalid number");
                while (index < input.length() && isDigit(input.charAt(index))) index++;
            }
            if (index < input.length() && input.charAt(index) == '.') {
                index++;
                int digits = index;
                while (index < input.length() && isDigit(input.charAt(index))) index++;
                if (digits == index) throw error("Invalid fractional number");
            }
            if (index < input.length() && (input.charAt(index) == 'e' || input.charAt(index) == 'E')) {
                index++;
                if (index < input.length() && (input.charAt(index) == '+' || input.charAt(index) == '-')) index++;
                int digits = index;
                while (index < input.length() && isDigit(input.charAt(index))) index++;
                if (digits == index) throw error("Invalid exponent");
            }
            try {
                return new BigDecimal(input.substring(start, index));
            } catch (NumberFormatException failure) {
                throw error("Invalid number");
            }
        }

        private static boolean isDigit(char c) {
            return c >= '0' && c <= '9';
        }

        private void expect(char expected) {
            skipWhitespace();
            if (index >= input.length() || input.charAt(index) != expected) {
                throw error("Expected '" + expected + "'");
            }
            index++;
        }

        private boolean consume(char expected) {
            skipWhitespace();
            if (index < input.length() && input.charAt(index) == expected) {
                index++;
                return true;
            }
            return false;
        }

        private void skipWhitespace() {
            while (index < input.length()) {
                char c = input.charAt(index);
                if (c != ' ' && c != '\t' && c != '\n' && c != '\r') return;
                index++;
            }
        }

        private BackupException error(String message) {
            return new BackupException(message + " at character " + index);
        }
    }
}
