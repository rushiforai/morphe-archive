/*
 * Ported from SysAdminDoc/hushfeed scripts/gen-l10n.py at 1f1f81a29ffbe8468a41067b22c05a50283ef9c4
 * (GPL-3.0): https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPinterest: Java instead of Python, tab tables only, one sorted key list with each
 * language's values beside it, ASCII-only output, and a refusal of invisible characters.
 */
package app.hushpinterest.tables;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Turns the translation tables into the Java class the extension carries.
 *
 * <p>Reads every {@code <lang>.tsv} in a folder (English, a tab, the translation, one row per line,
 * {@code #} comments) and writes {@code L10nTranslations.java}. The English text in the code is the
 * lookup key, so only the translations are stored. They travel in the extension's own DEX, since
 * HushPinterest adds no resources to Pinterest.
 *
 * <p>The keys are one sorted array for every language, and a language is its values in the same
 * order, joined into a few long strings that are cut up when the language is first read. A string
 * of its own for every value cost the DEX about 18 bytes of index and code each. Every character
 * past ASCII is written as an escape, so the file reads the same in any editor and can't hide a
 * character in plain sight.
 *
 * <p>Anything it can't make sense of stops the build with the file and line rather than being
 * dropped on the way past: a row with no source text, a key that begins with the comment character,
 * a duplicate, a control or invisible formatting character, and a translation whose placeholders
 * aren't the ones its key carries.
 *
 * <p>Context. A table may carry a comment line above a row, "# context: what the row is and where it
 * shows", and the reader skips it. A key is a whole sentence or phrase, never a lone word joined
 * into one, so a translator sees the sentence the words sit in.
 *
 * <p>Plurals. A count is written as two English keys, the one form and the other form, and
 * {@code L10n.quantity} picks between them by the phone language's CLDR plural rule. A language with
 * more forms keeps each extra one as a row keyed by the other form plus "|" and the CLDR category
 * name. A language whose "one" also covers counts past 1 (Russian 21, 31) keeps a "|one" row the
 * same way, with the count, for those. 1 itself still reads the one form's own row.
 *
 * <p>The build runs it. To check a table without a build, from the repository root:
 * {@code java buildSrc/src/main/java/app/hushpinterest/tables/L10nTables.java
 * extensions/shared/library/src/main/l10n <any folder>}.
 */
public final class L10nTables {
    private L10nTables() {
    }

    /**
     * Three languages have two ISO codes, and the two runtimes disagree about which one to give
     * back. Android's Locale.getLanguage() answers with the legacy code, a JVM since 17 with the
     * new one, so the same table has to be reachable under both.
     */
    private static final Map<String, String> ALIASES =
            Map.of("in", "id", "id", "in", "iw", "he", "he", "iw", "ji", "yi", "yi", "ji");

    /** Both spellings a format string can use, numbered and bare. */
    private static final Pattern PLACEHOLDER = Pattern.compile("%(?:\\d+\\$)?[a-zA-Z]");

    /** A plural form English doesn't have: the other form's key, a bar and the CLDR category. */
    private static final Pattern PLURAL_VARIANT = Pattern.compile("^(.+)\\|(?:zero|one|two|few|many)$", Pattern.DOTALL);

    private static final String COMMENT = "#";

    /**
     * What ends each value inside a joined string. A table can't hold it, since a control character
     * stops the build. L10nTable cuts on the same one.
     */
    private static final char END = 1;

    /** A string constant holds at most 65,535 bytes in a class file. */
    private static final int LONGEST = 60_000;

    /**
     * Characters that draw nothing without being control or format characters: Unicode's
     * Default_Ignorable fillers, joiners and selectors, and the blank braille cell.
     */
    private static final int[][] INVISIBLE = {
            {0x034F, 0x034F}, {0x115F, 0x1160}, {0x17B4, 0x17B5}, {0x180B, 0x180F}, {0x2800, 0x2800},
            {0x3164, 0x3164}, {0xFE00, 0xFE0F}, {0xFFA0, 0xFFA0}, {0xFFF0, 0xFFF8}, {0x1BCA0, 0x1BCA3},
            {0x1D173, 0x1D17A}, {0xE0000, 0xE0FFF},
    };

    public static void main(String[] args) throws IOException {
        System.out.println(generate(Path.of(args[0]), Path.of(args[1])));
    }

    /** Writes the class for the tables in {@code folder} under {@code output}, and says what it wrote. */
    public static String generate(Path folder, Path output) throws IOException {
        Map<String, Map<String, String>> tables = new TreeMap<>();
        try (Stream<Path> files = Files.list(folder)) {
            for (Path file : files.filter(path -> path.getFileName().toString().endsWith(".tsv")).sorted().toList()) {
                String name = file.getFileName().toString();
                tables.put(name.substring(0, name.length() - 4).toLowerCase(Locale.ROOT), read(file));
            }
        }
        if (tables.isEmpty()) throw new IllegalArgumentException("no .tsv tables in " + folder);
        Path file = output.resolve("app/hushpinterest/extension/shared/L10nTranslations.java");
        Files.createDirectories(file.getParent());
        Files.write(file, source(tables).getBytes(StandardCharsets.US_ASCII));
        return "wrote " + tables.values().stream().mapToInt(Map::size).sum() + " translations for "
                + String.join(", ", tables.keySet());
    }

    private static Map<String, String> read(Path file) throws IOException {
        Map<String, String> rows = new TreeMap<>();
        String text = Files.readString(file, StandardCharsets.UTF_8);
        // Excel writes a byte order mark on any round trip, and it would otherwise become part of
        // the first key.
        if (!text.isEmpty() && text.charAt(0) == 0xFEFF) text = text.substring(1);
        String[] lines = text.split("\r\n|\r|\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String at = file + ":" + (i + 1) + ": ";
            // A comment has no tab. One that does is a row whose key starts with the comment
            // character, and add refuses it by name rather than letting the line disappear.
            if (line.isEmpty() || (line.startsWith(COMMENT) && line.indexOf('\t') < 0)) continue;
            int tab = line.indexOf('\t');
            require(tab >= 0, at + "no tab");
            require(line.indexOf('\t', tab + 1) < 0, at + "more than one tab");
            add(rows, line.substring(0, tab).replace("\\n", "\n"), line.substring(tab + 1).replace("\\n", "\n"), at);
        }
        return rows;
    }

    private static void add(Map<String, String> rows, String english, String translated, String at) {
        String shown = english.replace("\n", "\\n");
        require(!english.isBlank(), at + "no source text");
        require(!translated.isBlank(), at + "no translation for: " + shown);
        require(!english.startsWith(COMMENT),
                at + "a key can't begin with " + COMMENT + ": it can't be told from a comment");
        for (String text : new String[]{english, translated}) {
            text.codePoints().filter(L10nTables::invisible).findFirst().ifPresent(character -> {
                throw new IllegalArgumentException(at + String.format("U+%04X", character)
                        + " is a control or invisible character: " + shown);
            });
        }
        // A dropped, added, renumbered or retyped placeholder, in one comparison. The runtime hands
        // the same arguments to whichever table is loaded, so a translation that asks for different
        // ones formats the wrong value or throws on the phone. Numbered placeholders may move.
        // Unnumbered ones keep their order, because String.format fills them positionally.
        Matcher variant = PLURAL_VARIANT.matcher(english);
        List<String> wanted = placeholders(variant.matches() ? variant.group(1) : english);
        List<String> given = placeholders(translated);
        boolean numbered = !wanted.isEmpty() && wanted.stream().allMatch(placeholder -> placeholder.contains("$"));
        boolean same = numbered ? wanted.stream().sorted().toList().equals(given.stream().sorted().toList())
                : wanted.equals(given);
        require(same, at + (numbered ? "numbered placeholders " : "placeholders ") + wanted + " became " + given
                + " in: " + shown);
        require(rows.put(english, translated) == null, at + "duplicate entry: " + shown);
    }

    private static List<String> placeholders(String text) {
        List<String> found = new ArrayList<>();
        Matcher matcher = PLACEHOLDER.matcher(text);
        while (matcher.find()) found.add(matcher.group());
        return found;
    }

    /** Whether a character is a control, formatting or other one nobody sees. A new line is wanted. */
    private static boolean invisible(int character) {
        if (character == '\n') return false;
        switch (Character.getType(character)) {
            case Character.CONTROL:
            case Character.FORMAT:
            case Character.PRIVATE_USE:
            case Character.UNASSIGNED:
            case Character.LINE_SEPARATOR:
            case Character.PARAGRAPH_SEPARATOR:
                return true;
            default:
                return Arrays.stream(INVISIBLE).anyMatch(range -> character >= range[0] && character <= range[1]);
        }
    }

    private static void require(boolean holds, String problem) {
        if (!holds) throw new IllegalArgumentException(problem);
    }

    private static String source(Map<String, Map<String, String>> tables) {
        // String order, which is what L10nTable's binary search compares by.
        TreeSet<String> keys = new TreeSet<>();
        tables.values().forEach(rows -> keys.addAll(rows.keySet()));

        StringBuilder out = new StringBuilder(2_000_000);
        out.append("""
                package app.hushpinterest.extension.shared;

                import java.util.Map;

                /**
                 * HushPinterest's text in every language the bundle carries.
                 *
                 * <p>Generated from extensions/shared/library/src/main/l10n by the build. Edit a table
                 * there, never this.
                 */
                public final class L10nTranslations {
                    private L10nTranslations() {
                    }

                    /** The language tags with a table, lower case. */
                """);
        out.append("    static final String[] LANGUAGES = {")
                .append(String.join(", ", tables.keySet().stream().map(L10nTables::literal).toList())).append("};\n");
        out.append("""

                    /**
                     * The table for one language tag, or null when nothing was translated into it.
                     * A language with two ISO codes answers to both, because Android reports the
                     * legacy one and a desktop JVM reports the new one.
                     */
                    static Map<String, String> of(String language) {
                        switch (language) {
                """);
        for (String tag : tables.keySet()) {
            out.append("            case ").append(literal(tag)).append(":\n");
            int dash = tag.indexOf('-');
            String alias = ALIASES.get(dash < 0 ? tag : tag.substring(0, dash));
            if (alias != null) {
                String other = dash < 0 ? alias : alias + tag.substring(dash);
                if (!tables.containsKey(other)) out.append("            case ").append(literal(other)).append(":\n");
            }
            out.append("                return new L10nTable(keys(), ").append(method(tag)).append("());\n");
        }
        out.append("""
                            default:
                                return null;
                        }
                    }

                    /** Every key any table has, in String's own order. */
                    private static String[] keys() {
                        return new String[]{
                """);
        for (String key : keys) out.append("                ").append(literal(key)).append(",\n");
        out.append("        };\n    }\n");
        for (Map.Entry<String, Map<String, String>> table : tables.entrySet()) {
            out.append("\n    private static String[] ").append(method(table.getKey())).append("() {\n")
                    .append("        return new String[]{\n");
            int bytes = 0;
            boolean open = false;
            for (String key : keys) {
                // A key this language has no row for keeps its place with nothing in it.
                String value = table.getValue().getOrDefault(key, "") + END;
                int length = value.chars().map(character -> character < 0x80 ? 1 : character < 0x800 ? 2 : 3).sum();
                if (open && bytes + length > LONGEST) {
                    out.append(",\n");
                    open = false;
                    bytes = 0;
                }
                out.append(open ? "\n                        + " : "                ").append(literal(value));
                open = true;
                bytes += length;
            }
            out.append(",\n        };\n    }\n");
        }
        return out.append("}\n").toString();
    }

    /** The method for a table: its tag, with the dash of a region left out. */
    private static String method(String tag) {
        return "values" + tag.substring(0, 1).toUpperCase(Locale.ROOT)
                + tag.substring(1).replace("-", "").replace("+", "");
    }

    private static String literal(String text) {
        StringBuilder out = new StringBuilder(text.length() + 16).append('"');
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character == '\\') out.append("\\\\");
            else if (character == '"') out.append("\\\"");
            else if (character == '\n') out.append("\\n");
            else if (character >= 0x20 && character < 0x7F) out.append(character);
            else out.append('\\').append(String.format("u%04x", (int) character));
        }
        return out.append('"').toString();
    }
}
