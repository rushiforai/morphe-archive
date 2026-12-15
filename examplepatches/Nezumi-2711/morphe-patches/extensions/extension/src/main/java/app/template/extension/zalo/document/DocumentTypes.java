package app.template.extension.zalo.document;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Android-free rules of the in-app document viewer: which files it opens and how text is read. */
public final class DocumentTypes {
    public static final int NONE = 0;
    public static final int PDF = 1;
    public static final int TEXT = 2;
    public static final int HTML = 3;

    /** Text and HTML are read up to this many bytes; the rest is cut with a note. */
    public static final int TEXT_LIMIT = 2 * 1024 * 1024;

    /** Text is shown in list rows of about this many chars, so a 2 MB file never lays out at once. */
    static final int CHUNK = 8000;

    private static final Set<String> TEXT_EXTENSIONS = new HashSet<>(Arrays.asList(
        "txt", "log", "csv", "tsv", "json", "xml", "md", "ini", "conf", "yaml", "yml",
        "kt", "java", "py", "js", "ts", "c", "cpp", "h", "sh", "sql"));

    private DocumentTypes() {
    }

    /** The viewer kind for a file name, by its extension; {@link #NONE} keeps Zalo's external open. */
    public static int kind(String fileName) {
        if (fileName == null) return NONE;
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) return NONE;
        String extension = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (extension.equals("pdf")) return PDF;
        if (extension.equals("html") || extension.equals("htm")) return HTML;
        return TEXT_EXTENSIONS.contains(extension) ? TEXT : NONE;
    }

    private static final Pattern STORED_PREFIX = Pattern.compile("^[0-9a-f]{32}_");
    private static final Pattern META_CHARSET = Pattern.compile("charset\\s*=\\s*[\"']?([A-Za-z0-9_.:-]+)",
        Pattern.CASE_INSENSITIVE);

    /** The name to show: Zalo stores downloads as {@code <md5>_<original name>}. */
    public static String title(String storedName) {
        if (storedName == null) return "";
        String original = STORED_PREFIX.matcher(storedName).replaceFirst("");
        return original.isEmpty() ? storedName : original;
    }

    /**
     * Decodes the first {@code length} bytes: by a byte order mark, else (HTML only) the charset the page
     * declares in its first 1 KB, else UTF-8.
     */
    public static String decode(byte[] bytes, int length, boolean html) {
        int start = 0;
        Charset charset = StandardCharsets.UTF_8;
        if (length >= 3 && (bytes[0] & 0xFF) == 0xEF && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) {
            start = 3;
        } else if (length >= 2 && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xFE) {
            start = 2;
            charset = StandardCharsets.UTF_16LE;
        } else if (length >= 2 && (bytes[0] & 0xFF) == 0xFE && (bytes[1] & 0xFF) == 0xFF) {
            start = 2;
            charset = StandardCharsets.UTF_16BE;
        } else if (html) {
            Matcher declared = META_CHARSET.matcher(new String(bytes, 0, Math.min(length, 1024), StandardCharsets.ISO_8859_1));
            if (declared.find()) {
                try {
                    charset = Charset.forName(declared.group(1));
                } catch (IllegalArgumentException unsupported) {
                    // Unknown or unsupported name: stay with UTF-8.
                }
            }
        }
        // A cut at TEXT_LIMIT can split the last character; the decoder replaces it.
        return new String(bytes, start, length - start, charset);
    }

    /** Splits text into rows of at most {@code max} chars, at a line break when one is in the row. */
    public static List<String> chunks(String text, int max) {
        List<String> rows = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(text.length(), start + max);
            if (end < text.length()) {
                int newline = text.lastIndexOf('\n', end - 1);
                if (newline >= start) end = newline + 1;
            }
            // A row's trailing line break would show as an empty line between rows.
            int shown = end > start && text.charAt(end - 1) == '\n' ? end - 1 : end;
            rows.add(text.substring(start, shown));
            start = end;
        }
        if (rows.isEmpty()) rows.add("");
        return rows;
    }
}
