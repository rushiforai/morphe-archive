package app.voidhack.extension.applemusic.diagnostics;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

final class ProcessLogs {
    private ProcessLogs() {}

    static byte[] read(InputStream input, int limit) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        while (out.size() < limit) {
            int size = input.read(buffer, 0, Math.min(buffer.length, limit - out.size()));
            if (size < 0) break;
            out.write(buffer, 0, size);
        }
        return out.toByteArray();
    }

    static String trace(byte[] bytes, boolean nativeTombstone) {
        if (nativeTombstone || binary(bytes)) return "[Binary tombstone or trace omitted]";
        return LogSanitizer.sanitizeText(new String(bytes, StandardCharsets.UTF_8));
    }

    private static boolean binary(byte[] bytes) {
        for (byte b : bytes) {
            if (b >= 0 && b < 32 && b != '\t' && b != '\r' && b != '\n') return true;
        }
        try {
            StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes));
            return false;
        } catch (CharacterCodingException invalidUtf8) {
            return true;
        }
    }

    static String ownLines(String logcat, int pid) {
        // Only accept complete threadtime records, even when --pid is supported.
        Pattern own = Pattern.compile("^\\d\\d-\\d\\d\\s+\\d\\d:\\d\\d:\\d\\d\\.\\d+\\s+" + pid + "\\s+\\d+\\s+");
        StringBuilder result = new StringBuilder();
        // Replay console messages can span multiple records under the same tag.
        for (String line : logcat.split("\n")) {
            if (!own.matcher(line).find() || line.contains("VoidhackReplay25:")
                    || line.contains("CONSOLE(")) continue;
            result.append(line).append('\n');
        }
        // Sanitize as a whole so PEM blocks covering multiple records stay redacted.
        return LogSanitizer.sanitizeText(result.toString());
    }
}
