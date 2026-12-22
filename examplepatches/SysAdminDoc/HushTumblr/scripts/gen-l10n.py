"""Turn the translation tables into the Java class the extension carries.

Ported from SysAdminDoc/hushfeed scripts/gen-l10n.py at 1f1f81a29ffbe8468a41067b22c05a50283ef9c4
(GPL-3.0). Modified for HushPinterest: tab tables only, the shared library's paths, ASCII-only
output, and a refusal of invisible characters.

Reads every extensions/shared/library/src/main/l10n/<lang>.tsv (English TAB translation, one
entry per line, # comments) and writes:

  extensions/shared/library/src/main/java/app/hushtumblr/extension/shared/L10nTranslations.java

The English text in the code is the lookup key, so only the translations are stored. They
travel in the extension's own DEX: HushTumblr adds no resources to Tumblr.

Every key any table has goes into one sorted array the languages share, so a lookup is a binary
search. A language is a holder class of its own, so its text is read only once that language is
asked for, and its translations are one packed string per 60,000 bytes, in the keys' order with a
separator between them, split into an array the first time it's read. A row per string constant
and the instructions storing each cost about 19 bytes of DEX apiece, on every row of every
language. Every character past ASCII is written as a \\u escape, so the generated file reads the
same in any editor and can't hide a character in plain sight, and each translation sits under its
key in a comment, so a diff of the generated file still reads as one.

Anything it can't make sense of stops the run with the file and line rather than being dropped
on the way past: a row with no source text, a key that begins with the comment character, a
duplicate, a control or invisible formatting character, and a translation whose placeholders
aren't the ones its key carries. L10nCatalogTest makes the same checks of the generated class,
so a table edited without running this fails the build.

Context. A table may carry a comment line above a row, "# context: what the row is and where it
shows", and the reader skips it. A key is a whole sentence or phrase, never a lone word joined
into one, so a translator sees the sentence the words sit in.

Plurals. A count is written as two English keys, the one form and the other form, and
L10n.quantity picks between them by the phone language's CLDR plural rule. A language with more
forms keeps each extra one as a row keyed by the other form plus "|" and the CLDR category name.

Run from the repository root: python scripts/gen-l10n.py
"""
import io
import os
import re
import sys
import unicodedata

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
L10N = os.path.join(ROOT, "extensions", "shared", "library", "src", "main", "l10n")
JAVA = os.path.join(ROOT, "extensions", "shared", "library", "src", "main", "java", "app", "hushtumblr",
                    "extension", "shared", "L10nTranslations.java")

# Keys stored per generated method. Each store is about 8 bytes of bytecode, so 1,000 of them
# stay far inside the 64 KB limit on one method.
CHUNK = 1000

# What a language's packed translations are joined with. add() refuses every control character
# in a row, so no translation can hold it.
SEPARATOR = "\x1f"

# A Java string constant holds at most 65535 bytes of modified UTF-8, the sum of a folded
# "a" + "b" included. A packed literal is cut before it reaches this.
LITERAL_BYTES = 60000

# Three languages have two ISO codes, and the two runtimes disagree about which one to give
# back. Android's Locale.getLanguage() answers with the legacy code, a JVM since 17 answers with
# the new one, so the same table has to be reachable under both.
ALIASES = {"in": "id", "id": "in", "iw": "he", "he": "iw", "ji": "yi", "yi": "ji"}

# Both spellings a format string can use, numbered and bare.
PLACEHOLDER = re.compile(r"%(?:\d+\$)?[a-zA-Z]")

COMMENT = "#"

# A plural form English doesn't have: the other form's key, a bar and the CLDR category.
PLURAL_VARIANT = re.compile(r"^(?P<base>.+)\|(?P<category>zero|one|two|few|many)$")


def plural_base(english):
    """The other form a |category row belongs to, or the key itself for an ordinary row."""
    match = PLURAL_VARIANT.match(english)
    return match.group("base") if match else english


# Characters that draw nothing without being control or format characters: Unicode's
# Default_Ignorable fillers, joiners and selectors, and the blank braille cell.
INVISIBLE_RANGES = [
    (0x034F, 0x034F), (0x115F, 0x1160), (0x17B4, 0x17B5), (0x180B, 0x180F), (0x2800, 0x2800),
    (0x3164, 0x3164), (0xFE00, 0xFE0F), (0xFFA0, 0xFFA0), (0xFFF0, 0xFFF8), (0x1BCA0, 0x1BCA3),
    (0x1D173, 0x1D17A), (0xE0000, 0xE0FFF),
]


def invisible(text):
    """The first control, formatting or other invisible character in text, or None. Newlines
    are \\n by now."""
    for char in text:
        if char == "\n":
            continue
        if unicodedata.category(char) in ("Cc", "Cf", "Co", "Cn", "Zl", "Zp"):
            return char
        if any(low <= ord(char) <= high for low, high in INVISIBLE_RANGES):
            return char
    return None


def add(entries, english, translated, path, number):
    english = english.replace("\\n", "\n")
    translated = translated.replace("\\n", "\n")
    if not english.strip():
        sys.exit("%s:%d: no source text" % (path, number))
    if not translated.strip():
        sys.exit("%s:%d: no translation for: %s" % (path, number, english))
    if english.startswith(COMMENT):
        sys.exit("%s:%d: a key can't begin with %s: it can't be told from a comment"
                 % (path, number, COMMENT))
    if english in entries:
        sys.exit("%s:%d: duplicate entry: %s" % (path, number, english))
    for text in (english, translated):
        char = invisible(text)
        if char is not None:
            sys.exit("%s:%d: U+%04X is a control or invisible character: %s"
                     % (path, number, ord(char), english))
    # A dropped, added, renumbered or retyped placeholder, in one comparison. The runtime hands
    # the same arguments to whichever table is loaded, so a translation that asks for different
    # ones formats the wrong value or throws on the phone. Numbered placeholders may move;
    # unnumbered ones keep their order, because String.format fills them positionally.
    wanted = PLACEHOLDER.findall(plural_base(english))
    given = PLACEHOLDER.findall(translated)
    all_numbered = all("$" in p for p in wanted) if wanted else False
    if all_numbered:
        if sorted(wanted) != sorted(given):
            sys.exit("%s:%d: numbered placeholders %s became %s in: %s"
                     % (path, number, wanted, given, english.replace("\n", "\\n")))
    elif wanted != given:
        sys.exit("%s:%d: placeholders %s became %s in: %s"
                 % (path, number, wanted, given, english.replace("\n", "\\n")))
    entries[english] = translated


def read(path):
    entries = {}
    # utf-8-sig, not utf-8: Excel writes a byte order mark on any round trip, and it would
    # otherwise become part of the first key.
    with io.open(path, encoding="utf-8-sig") as handle:
        for number, line in enumerate(handle, 1):
            line = line.rstrip("\r\n")
            if not line:
                continue
            # A comment has no tab. One that does is an entry whose key starts with the comment
            # character, and add() refuses it by name rather than letting the line disappear.
            if line.startswith(COMMENT) and "\t" not in line:
                continue
            if "\t" not in line:
                sys.exit("%s:%d: no tab" % (path, number))
            english, translated = line.split("\t", 1)
            if "\t" in translated:
                sys.exit("%s:%d: more than one tab" % (path, number))
            add(entries, english, translated, path, number)
    return entries



def escaped(text):
    """text as it goes between the quotes of a Java literal, ASCII only."""
    out = []
    for char in text:
        code = ord(char)
        if char == "\\":
            out.append("\\\\")
        elif char == '"':
            out.append('\\"')
        elif char == "\n":
            out.append("\\n")
        elif code < 0x20:
            # Only the separator gets here: add() refuses every other control character. Three
            # octal digits always, so a digit after it can't be read as part of the escape.
            out.append("\\%03o" % code)
        elif code < 0x80:
            out.append(char)
        elif code <= 0xFFFF:
            out.append("\\u%04x" % code)
        else:
            # Past the Basic Multilingual Plane a Java char is half of a surrogate pair.
            code -= 0x10000
            out.append("\\u%04x\\u%04x" % (0xD800 + (code >> 10), 0xDC00 + (code & 0x3FF)))
    return "".join(out)


def literal(text):
    return '"%s"' % escaped(text)


def mutf8_length(text):
    """The bytes a class file spends on text: modified UTF-8, which writes a character past the
    Basic Multilingual Plane as two three-byte surrogates."""
    total = 0
    for char in text:
        code = ord(char)
        if 0 < code < 0x80:
            total += 1
        elif code < 0x800:
            total += 2
        elif code <= 0xFFFF:
            total += 3
        else:
            total += 6
    return total


def java_order(text):
    """The order String.compareTo sorts in, by UTF-16 code unit. Big-endian UTF-16 bytes compare
    the same way; Python's own order, by code point, differs past the BMP."""
    return text.encode("utf-16-be")


def class_name(lang):
    """The holder class for a table. Only the first letter is raised, so pt-rBR stays apart."""
    name = lang.replace("-", "_").replace("+", "_")
    return name[:1].upper() + name[1:]


def packed(lang, keys, entries):
    """A language's translations as the Java arguments to unpack(): each one under its key in a
    comment, nothing where the language has none, cut into literals a class file can hold."""
    rows = []
    for index, key in enumerate(keys):
        value = entries.get(key, "")
        text = value if index == len(keys) - 1 else value + SEPARATOR
        if mutf8_length(text) > LITERAL_BYTES:
            sys.exit("%s: a translation too long for one Java string: %s" % (lang, key))
        rows.append((key, value, text))

    literals = []
    current = []
    size = 0
    for key, value, text in rows:
        length = mutf8_length(text)
        if current and size + length > LITERAL_BYTES:
            literals.append(current)
            current = []
            size = 0
        current.append((key, value, text))
        size += length
    if current:
        literals.append(current)

    lines = []
    for number, group in enumerate(literals):
        for index, (key, value, text) in enumerate(group):
            note = "" if value else " (no translation)"
            lines.append("                // %s%s" % (escaped(key), note))
            joiner = "" if index == 0 else "+ "
            lines.append("                %s%s" % (joiner, literal(text)))
        if number < len(literals) - 1:
            lines[-1] += ","
    return lines


def main():
    tables = {}
    for name in sorted(os.listdir(L10N)):
        if not name.endswith(".tsv"):
            continue
        tables[name[:-4]] = read(os.path.join(L10N, name))
    if not tables:
        sys.exit("no .tsv tables in " + L10N)

    keys = sorted(set().union(*tables.values()), key=java_order)

    lines = [
        "/*",
        " * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),",
        " * modified for HushTumblr (Tumblr), 2026.",
        " *",
        " * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),",
        " * modified for HushPinterest (Pinterest), 2026.",
        " *",
        " * Copyright 2026 Hushfacebook contributors",
        " * https://github.com/SysAdminDoc/Hushfacebook",
        " */",
        "package app.hushtumblr.extension.shared;",
        "",
        "import java.util.AbstractMap;",
        "import java.util.AbstractSet;",
        "import java.util.Arrays;",
        "import java.util.Iterator;",
        "import java.util.Map;",
        "import java.util.NoSuchElementException;",
        "import java.util.Set;",
        "",
        "/**",
        " * HushTumblr's text in every language the bundle carries.",
        " *",
        " * <p>Generated by scripts/gen-l10n.py from extensions/shared/library/src/main/l10n. Don't",
        " * edit it by hand: edit the table and run the script.",
        " *",
        " * <p>The languages share one sorted array of the English keys, so a lookup is a binary search,",
        " * and a language holds only its translations, in the keys' order. Each language is a class of",
        " * its own, read the first time that language is asked for and kept from then on.",
        " */",
        "public final class L10nTranslations {",
        "    private L10nTranslations() {",
        "    }",
        "",
    ]

    languages = sorted(tables)
    lines.append("    /** The language tags with a table, lower case. */")
    lines.append("    static final String[] LANGUAGES = {%s};"
                 % ", ".join(literal(lang.lower()) for lang in languages))
    lines.append("")
    lines.append("    /** What a language's packed translations are split at. No row can hold a control character. */")
    lines.append("    private static final char SEPARATOR = %s;" % ("'%s'" % escaped(SEPARATOR)))
    lines.append("")
    lines.append("    /** Every English key some table translates, in {@link String#compareTo} order. */")
    lines.append("    private static final String[] KEYS = keys();")
    lines.append("")
    lines.append("    /**")
    lines.append("     * The table for one language tag, or null when nothing was translated into it.")
    lines.append("     * A language with two ISO codes answers to both, because Android reports the")
    lines.append("     * legacy one and a desktop JVM reports the new one. The same table comes back")
    lines.append("     * every time.")
    lines.append("     */")
    lines.append("    static Map<String, String> of(String language) {")
    lines.append("        switch (language) {")
    known = [other.lower() for other in languages]
    for lang in languages:
        name = lang.lower()
        labels = [name]
        head, dash, tail = name.partition("-")
        alias = ALIASES.get(head)
        if alias and alias + dash + tail not in known:
            labels.append(alias + dash + tail)
        for label in labels:
            lines.append("            case %s:" % literal(label))
        lines.append("                return %s.TABLE;" % class_name(lang))
    lines.append("            default:")
    lines.append("                return null;")
    lines.append("        }")
    lines.append("    }")

    lines.extend([
        "",
        "    /**",
        "     * One language's translations, packed as the generator wrote them: one per key, in",
        "     * {@link #KEYS}'s order, with {@link #SEPARATOR} between them and nothing where the",
        "     * language has no translation. Split here, the text is one string constant in the DEX",
        "     * rather than one per row with the instructions that stored each.",
        "     */",
        "    private static String[] unpack(String... parts) {",
        "        String text = parts.length == 1 ? parts[0] : String.join(\"\", parts);",
        "        String[] values = new String[KEYS.length];",
        "        int start = 0;",
        "        for (int index = 0; index < values.length && start <= text.length(); index++) {",
        "            int end = text.indexOf(SEPARATOR, start);",
        "            if (end < 0) end = text.length();",
        "            if (end > start) values[index] = text.substring(start, end);",
        "            start = end + 1;",
        "        }",
        "        return values;",
        "    }",
        "",
        "    /** A language's translations read through {@link #KEYS}, as a map nothing can change. */",
        "    private static final class Table extends AbstractMap<String, String> {",
        "        private final String[] values;",
        "        private final int size;",
        "",
        "        Table(String[] values) {",
        "            this.values = values;",
        "            int count = 0;",
        "            for (String value : values) {",
        "                if (value != null) count++;",
        "            }",
        "            size = count;",
        "        }",
        "",
        "        @Override",
        "        public String get(Object key) {",
        "            if (!(key instanceof String)) return null;",
        "            int at = Arrays.binarySearch(KEYS, key);",
        "            return at < 0 ? null : values[at];",
        "        }",
        "",
        "        @Override",
        "        public boolean containsKey(Object key) {",
        "            return get(key) != null;",
        "        }",
        "",
        "        @Override",
        "        public int size() {",
        "            return size;",
        "        }",
        "",
        "        @Override",
        "        public Set<Map.Entry<String, String>> entrySet() {",
        "            return new AbstractSet<Map.Entry<String, String>>() {",
        "                @Override",
        "                public int size() {",
        "                    return size;",
        "                }",
        "",
        "                @Override",
        "                public Iterator<Map.Entry<String, String>> iterator() {",
        "                    return new Iterator<Map.Entry<String, String>>() {",
        "                        private int next = translated(0);",
        "",
        "                        @Override",
        "                        public boolean hasNext() {",
        "                            return next < values.length;",
        "                        }",
        "",
        "                        @Override",
        "                        public Map.Entry<String, String> next() {",
        "                            if (next >= values.length) throw new NoSuchElementException();",
        "                            Map.Entry<String, String> row =",
        "                                    new AbstractMap.SimpleImmutableEntry<>(KEYS[next], values[next]);",
        "                            next = translated(next + 1);",
        "                            return row;",
        "                        }",
        "                    };",
        "                }",
        "            };",
        "        }",
        "",
        "        /** The first place from start on that has a translation, or the end. */",
        "        private int translated(int start) {",
        "            while (start < values.length && values[start] == null) start++;",
        "            return start;",
        "        }",
        "    }",
    ])

    chunks = [keys[at:at + CHUNK] for at in range(0, len(keys), CHUNK)]
    lines.append("")
    lines.append("    private static String[] keys() {")
    lines.append("        String[] keys = new String[%d];" % len(keys))
    for index in range(len(chunks)):
        lines.append("        keys%d(keys);" % index)
    lines.append("        return keys;")
    lines.append("    }")
    at = 0
    for index, chunk in enumerate(chunks):
        lines.append("")
        lines.append("    private static void keys%d(String[] keys) {" % index)
        for key in chunk:
            lines.append("        keys[%d] = %s;" % (at, literal(key)))
            at += 1
        lines.append("    }")

    total = 0
    for lang in languages:
        entries = tables[lang]
        total += len(entries)
        lines.append("")
        lines.append("    /** %s, %d rows. */" % (literal(lang)[1:-1], len(entries)))
        lines.append("    private static final class %s {" % class_name(lang))
        lines.append("        static final Map<String, String> TABLE = new Table(unpack(")
        body = packed(lang, keys, entries)
        body[-1] += "));"
        lines.extend(body)
        lines.append("    }")

    lines.append("}")

    with io.open(JAVA, "w", encoding="ascii", newline="\n") as handle:
        handle.write("\n".join(lines) + "\n")
    print("wrote %d translations of %d keys for %s" % (total, len(keys), ", ".join(languages)))


if __name__ == "__main__":
    main()
