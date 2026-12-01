package app.eviepatches.extension;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.regex.Pattern;

public final class BackupPreferences {
    public static final int MAX_BYTES = 2 * 1024 * 1024;
    public static final int MAX_DEPTH = 16;
    public static final int MAX_TOKENS = 100_000;
    private static final Pattern NUMBER = Pattern.compile("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?");

    private BackupPreferences() {}

    public static String read(File file) throws IOException {
        if (file.length() > MAX_BYTES) throw new IOException("Backup preferences exceed the 2 MiB limit.");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (FileInputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (bytes.size() + count > MAX_BYTES) {
                    throw new IOException("Backup preferences exceed the 2 MiB limit.");
                }
                bytes.write(buffer, 0, count);
            }
        }
        String json = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes.toByteArray())).toString();
        validateBudget(json);
        return json;
    }

    public static void write(File file, String json) throws IOException {
        if (json.length() > MAX_BYTES) throw new IOException("Backup preferences exceed the 2 MiB limit.");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) throw new IOException("Backup preferences exceed the 2 MiB limit.");
        validateBudget(json);
        Files.write(file.toPath(), bytes);
    }

    // Bound the entire document, including ignored fields, before Android's lenient DOM parser runs.
    private static void validateBudget(String json) throws IOException {
        char[] closing = new char[MAX_DEPTH];
        int depth = 0;
        int tokens = 0;
        for (int index = 0; index < json.length(); index++) {
            char character = json.charAt(index);
            if (character == ' ' || character == '\t' || character == '\r' || character == '\n') continue;
            if (++tokens > MAX_TOKENS) throw new IOException("Backup preferences exceed the 100,000 token limit.");
            if (character == ',' || character == ':') continue;
            if (character == '{' || character == '[') {
                if (depth == MAX_DEPTH) throw new IOException("Backup preferences exceed the nesting limit of 16.");
                closing[depth++] = character == '{' ? '}' : ']';
            } else if (character == '}' || character == ']') {
                if (depth == 0 || closing[--depth] != character) throw new IOException("Invalid preference JSON structure.");
            } else if (character == '"') {
                boolean ended = false;
                while (++index < json.length()) {
                    character = json.charAt(index);
                    if (character < 0x20) throw new IOException("Invalid control character in preference JSON.");
                    if (character == '\\') {
                        if (++index == json.length()) break;
                        character = json.charAt(index);
                        if (character == 'u') {
                            for (int digit = 0; digit < 4; digit++) {
                                if (++index == json.length()
                                        || Character.digit(json.charAt(index), 16) < 0) {
                                    throw new IOException("Invalid Unicode escape in preference JSON.");
                                }
                            }
                        } else if ("\"\\/bfnrt".indexOf(character) < 0) {
                            throw new IOException("Invalid escape in preference JSON.");
                        }
                    } else if (character == '"') {
                        ended = true;
                        break;
                    }
                }
                if (!ended) throw new IOException("Unterminated string in preference JSON.");
            } else {
                int start = index;
                while (index < json.length() && " \t\r\n,:{}[]".indexOf(json.charAt(index)) < 0) index++;
                String literal = json.substring(start, index--);
                if (!"true".equals(literal) && !"false".equals(literal) && !"null".equals(literal)
                        && !NUMBER.matcher(literal).matches()) {
                    throw new IOException("Unsupported token in preference JSON.");
                }
            }
        }
        if (depth != 0) throw new IOException("Unclosed container in preference JSON.");
    }
}
