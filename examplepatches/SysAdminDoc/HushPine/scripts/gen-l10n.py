"""Turn the settings translation tables into Java classes the extension carries.

Reads every extensions/pinedrama/src/main/l10n/<lang>.tsv (English TAB translation, one entry
per line, # comments) or <lang>.csv (a source,target header and one row per entry, which is
the form Weblate hosts) and writes, in
extensions/pinedrama/src/main/java/app/morphe/extension/pinedrama/settings/:

  L10nTranslations.java          the language list and the lookup
  L10nTranslations<Lang>.java    one language's table each (L10nTranslationsDe.java, ...)

The English text in the code is the lookup key, so only the translations are stored. They
travel in the extension's own DEX rather than in PineDrama's resources: merging a few hundred
strings into an app whose resource table already holds 74,765 of them costs more than 250 MB
of patching memory, which is more than Morphe Manager gives by default (measured 2026-09-06).

Each language's table is filled by several methods so no single one approaches the 64 KB
bytecode limit. One file holding every language reached 2,500 KB on 2026-10-12, the most
Android Lint reads, and the lint gate failed on it; a file per language keeps each under 450 KB.

Anything it cannot make sense of stops the run with the file and line rather than being dropped
on the way past: a row with no source text, a key that begins with the comment character, and a
translation whose placeholders are not the ones its key carries. The placeholder comparison is
the same one SettingsL10nTest makes of the generated class, brought forward so that running this
by hand cannot report "wrote N translations" over a table that would fail the build.

The English base it writes is the union of the language tables, so a code string nobody has
translated yet reaches Weblate only once it is in one of them. What holds every code string to
a table is SettingsL10nTest.everySettingsStringHasATranslationEntry, which builds the real
preference rows and demands each rendered string be a key. This script cannot see those rows.

Context. A .tsv table may carry a comment line above a row, "# context: what the row is and
where it shows", and the reader skips it; a key is a whole sentence or phrase, never a lone
unit or conjunction, so a translator sees the sentence the words sit in ("%1$s days", not
"days"; "%1$s, %2$s or %3$s", not "or").

Plurals. A count is written as two English keys, the one form ("1 result") and the other form
("%1$d results"), and L10n.quantity picks between them by the phone language's CLDR plural rule
rather than by count == 1. Android 6 uses the shipped languages' integer rules from CLDR 48;
newer Android versions keep their platform ICU rules. Russian already uses extra forms.
A language with more forms keeps each extra form as a row keyed by the other
form plus "|" and the CLDR category name: "%1$d results|few" and "%1$d results|many". The one
form says 1 outright, so a language whose one category takes other counts too (Russian's 21 and
101) adds "%1$d results|one" for those. Such a row is a translation of the other form, so it is
held to that form's placeholders and it is left out of the English base, which lists source
strings only.

Run from the repository root: python scripts/gen-l10n.py
"""
import base64
import csv
import gzip
import os
import re
import struct
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
L10N = os.path.join(ROOT, "extensions", "pinedrama", "src", "main", "l10n")
JAVA = os.path.join(ROOT, "extensions", "pinedrama", "src", "main", "java", "app", "morphe",
                    "extension", "pinedrama", "settings", "L10nTranslations.java")

# Base64 line width for generated Java string chunks (matches GeneratedFeatureGateCatalog).
B64_LINE = 120

# Three languages have two ISO codes, and the two runtimes disagree about which one to give
# back. Android's Locale.getLanguage() answers with the legacy code, a JVM since 17 answers
# with the new one, so the same table has to be reachable under both or the tests and the
# phone read different tables.
ALIASES = {"in": "id", "id": "in", "iw": "he", "he": "iw", "ji": "yi", "yi": "ji"}

# The keys are English, so there is no English translation table. This file is the list of what
# there is to translate, which is what Weblate calls a monolingual base.
ENGLISH_BASE = "en"


# The header Weblate writes and expects. A third column is allowed and ignored: Weblate adds
# "context" and the key here is the English text itself, so there is nothing for it to carry.
CSV_HEADER = ["source", "target"]

# Both spellings a format string can use, numbered and bare. Matching only "%1$s" let a plain
# "%s" through, and an invented placeholder with it.
PLACEHOLDER = re.compile(r"%(?:\d+\$)?[a-zA-Z]")

# What a comment line starts with. A key legitimately beginning with it cannot be told from a
# comment, so an entry that starts with it is refused rather than guessed at.
COMMENT = "#"

# A plural form English does not have: the other form's key, a bar and the CLDR category. It is
# a translation of that other form, not a source string of its own.
PLURAL_VARIANT = re.compile(r"^(?P<base>.+)\|(?P<category>zero|one|two|few|many)$")


def plural_base(english):
    """The other form a |category row belongs to, or the key itself for an ordinary row."""
    match = PLURAL_VARIANT.match(english)
    return match.group("base") if match else english


def read(path):
    """One table, from either form. A newline is the two characters \\n in both."""
    if path.endswith(".csv"):
        return read_csv(path)
    return read_tsv(path)


def add(entries, english, translated, path, number):
    english = english.replace("\\n", "\n")
    translated = translated.replace("\\n", "\n")
    if not english.strip():
        sys.exit(f"{path}:{number}: no source text")
    if english.startswith(COMMENT):
        sys.exit(f"{path}:{number}: a key cannot begin with {COMMENT}: it cannot be told from a comment")
    if english in entries:
        sys.exit(f"{path}:{number}: duplicate entry: {english}")
    # A dropped, added, renumbered or retyped placeholder, in one comparison. The runtime hands
    # the same arguments to whichever table is loaded, so a translation that asks for different
    # ones formats the wrong value or throws on the phone.
    #
    # When every placeholder is numbered (%1$d, %2$s), a translation may use them in any order
    # and the set must match. Unnumbered placeholders (%d, %s) keep their order, because
    # String.format fills them positionally.
    wanted = PLACEHOLDER.findall(plural_base(english))
    given = PLACEHOLDER.findall(translated)
    all_numbered = all("$" in p for p in wanted) if wanted else False
    shown = english.replace("\n", "\\n")
    if all_numbered:
        if sorted(wanted) != sorted(given):
            sys.exit(f"{path}:{number}: numbered placeholders {wanted} became {given} in: {shown}")
    elif wanted != given:
        sys.exit(f"{path}:{number}: placeholders {wanted} became {given} in: {shown}")
    entries[english] = translated


def read_tsv(path):
    entries = {}
    # utf-8-sig, not utf-8: Excel writes a byte order mark on any round trip, and it would
    # otherwise become part of the first key.
    with open(path, encoding="utf-8-sig") as handle:
        for number, line in enumerate(handle, 1):
            line = line.rstrip("\r\n")
            if not line:
                continue
            # A comment has no tab. One that does is an entry whose key starts with the comment
            # character, and add() refuses it by name rather than letting the line disappear.
            if line.startswith(COMMENT) and "\t" not in line:
                continue
            if "\t" not in line:
                sys.exit(f"{path}:{number}: no tab")
            english, translated = line.split("\t", 1)
            add(entries, english, translated, path, number)
    return entries


def read_csv(path):
    """The Weblate form: a source,target header, then one row per entry.

    Comma delimited with a header on purpose. Weblate's own documentation calls its dialect
    auto-detection unreliable, so the file says what it is rather than leaving it to be guessed.
    """
    entries = {}
    with open(path, encoding="utf-8-sig", newline="") as handle:
        rows = csv.reader(handle)
        header = next(rows, None)
        if header is None:
            sys.exit(f"{path}: no header")
        if [column.strip().lower() for column in header[:2]] != CSV_HEADER:
            sys.exit(f"{path}:1: the header has to start source,target, not {','.join(header)}")
        for number, row in enumerate(rows, 2):
            # A blank line between entries is nothing. A row with columns but no source text is
            # a row that lost its key, which add() reports rather than skipping.
            if not row:
                continue
            if len(row) < 2:
                sys.exit(f"{path}:{number}: no target column")
            add(entries, row[0], row[1], path, number)
    return entries


def write_english_base(tables, path):
    """The monolingual base Weblate reads to know what there is to translate.

    Every key any table carries, with itself as the target. The gate refuses a language table
    that is missing a key or carries one nothing shows any more, so the union is the whole set.
    """
    keys = set()
    for entries in tables.values():
        # A |category row is a language's extra plural form of a key the base already lists.
        keys.update(english for english in entries if not PLURAL_VARIANT.match(english))
    with open(path, "w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle, lineterminator="\n")
        writer.writerow(CSV_HEADER)
        for english in sorted(keys):
            escaped = english.replace("\n", "\\n")
            writer.writerow([escaped, escaped])
    return len(keys)


def literal(text):
    out = text.replace("\\", "\\\\").replace('"', '\\"')
    out = out.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t")
    return f'"{out}"'


def java_name(lang):
    return lang.replace("-", "_").replace("+", "_")


def method_name(lang):
    """The suffix naming a table's class. Only the first letter is raised: capitalize() lowered
    the rest, so pt-rBR became Pt_rbr and two tags differing in case would have collided."""
    name = java_name(lang)
    return name[:1].upper() + name[1:]


def class_name(lang):
    return os.path.splitext(os.path.basename(JAVA))[0] + method_name(lang)


HEADER = [
    "/*",
    " * Copyright 2026 Hushfeed contributors",
    " * https://github.com/SysAdminDoc/HushPine",
    " *",
    " * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).",
    " */",
    "package app.morphe.extension.pinedrama.settings;",
    "",
]


def gzip_b64_lines(payload):
    """Deterministic, OS-independent gzip+Base64 chunks suitable for a Java String[] initializer."""
    raw = bytearray(gzip.compress(payload, compresslevel=9, mtime=0))
    # RFC 1952 byte 9 is the OS identifier; force 0xFF (unknown) so Windows and Linux match byte-for-byte.
    raw[9] = 0xFF
    encoded = base64.b64encode(bytes(raw)).decode("ascii")
    return [f'            "{encoded[at:at + B64_LINE]}",' for at in range(0, len(encoded), B64_LINE)]


def pack_string(buf, text):
    encoded = text.encode("utf-8")
    buf.extend(struct.pack(">I", len(encoded)))
    buf.extend(encoded)


def keys_class(all_keys):
    """Shared sorted English key table, compressed once instead of repeated across every language."""
    buf = bytearray()
    buf.extend(struct.pack(">I", len(all_keys)))
    for key in all_keys:
        pack_string(buf, key)
    name = os.path.splitext(os.path.basename(JAVA))[0] + "Keys"
    lines = HEADER + [
        f"/** Shared English keys for {{@link L10nTranslations}}, generated by scripts/gen-l10n.py. Do not edit by hand. */",
        f"final class {name} {{",
        f"    private {name}() {{",
        "    }",
        "",
        "    static final String[] GZIP_BASE64 = {",
    ]
    lines.extend(gzip_b64_lines(bytes(buf)))
    lines.extend([
        "    };",
        "}",
    ])
    return name, lines


def language_class(lang, entries, key_index):
    """One language's table as a compressed (keyIndex, translation) stream."""
    pairs = [(key_index[english], entries[english]) for english in sorted(entries)]
    buf = bytearray()
    buf.extend(struct.pack(">I", len(pairs)))
    for idx, translated in pairs:
        buf.extend(struct.pack(">I", idx))
        pack_string(buf, translated)
    name = class_name(lang)
    lines = HEADER + [
        f"/** The {lang} table of {{@link L10nTranslations}}, generated by scripts/gen-l10n.py. Do not edit by hand. */",
        f"final class {name} {{",
        f"    private {name}() {{",
        "    }",
        "",
        "    static final String[] GZIP_BASE64 = {",
    ]
    lines.extend(gzip_b64_lines(bytes(buf)))
    lines.extend([
        "    };",
        "}",
    ])
    return lines


def write_java(path, lines):
    with open(path, "w", encoding="utf-8", newline="\n") as handle:
        handle.write("\n".join(lines) + "\n")


def main():
    tables = {}
    seen = {}
    for name in sorted(os.listdir(L10N)):
        if not name.endswith(".tsv") and not name.endswith(".csv"):
            continue
        lang = name[:-4]
        # en.csv is the base Weblate translates from, not a translation of anything.
        if lang == ENGLISH_BASE:
            continue
        if lang in seen:
            sys.exit(f"{lang} is in both {seen[lang]} and {name}: keep one form per language")
        seen[lang] = name
        tables[lang] = read(os.path.join(L10N, name))
    if not tables:
        sys.exit("no .tsv or .csv tables in " + L10N)
    # Translators read a language's release notes beside its table, and the release text checks
    # every table's notes, so a table with none is a language the notes skip without a word.
    missing = [lang for lang in tables if not os.path.isfile(os.path.join(L10N, "notes", lang + ".txt"))]
    if missing:
        sys.exit(f"no notes/<lang>.txt for {', '.join(missing)}: translate notes/{ENGLISH_BASE}.txt for it")

    all_keys = sorted({english for entries in tables.values() for english in entries})
    key_index = {english: idx for idx, english in enumerate(all_keys)}
    keys_cls_name, keys_lines = keys_class(all_keys)

    lines = HEADER + [
        "import java.io.ByteArrayInputStream;",
        "import java.io.DataInputStream;",
        "import java.io.IOException;",
        "import java.lang.ref.SoftReference;",
        "import java.nio.charset.StandardCharsets;",
        "import java.util.HashMap;",
        "import java.util.Map;",
        "import java.util.zip.GZIPInputStream;",
        "",
        "/**",
        " * The settings text in every language the bundle carries.",
        " *",
        " * Generated by scripts/gen-l10n.py from extensions/pinedrama/src/main/l10n. Do not edit by",
        " * hand: edit the table under src/main/l10n and run the script.",
        " *",
        " * The translations live here rather than in PineDrama's resources because merging them into",
        " * a resource table of 74,765 strings costs more patching memory than Morphe Manager gives",
        " * by default. The shared English keys and each language's values are stored as deterministic",
        " * gzip+Base64 blobs and decoded on demand, keeping the extension DEX compact and well below",
        " * Android Lint's per-file size limit.",
        " */",
        "public final class L10nTranslations {",
        "    private static volatile SoftReference<String[]> cachedKeys;",
        "",
        "    private L10nTranslations() {",
        "    }",
        "",
    ]

    languages = sorted(tables)
    lines.append("    /** The language tags with a table, lower case, in the order they are tried. */")
    tags = ", ".join(literal(lang.lower()) for lang in languages)
    lines.append(f"    static final String[] LANGUAGES = {{{tags}}};")
    lines.append("")
    lines.append("    /**")
    lines.append("     * The table for one language tag, or null when nothing was translated into it.")
    lines.append("     * A language with two ISO codes answers to both, because Android reports the")
    lines.append("     * legacy one and a desktop JVM reports the new one.")
    lines.append("     */")
    lines.append("    static Map<String, String> of(String language) {")
    lines.append("        switch (language) {")
    known = [other.lower() for other in languages]
    for lang in languages:
        name = lang.lower()
        labels = [name]
        # The alias is on the language, so a regional table answers to both spellings too.
        head, dash, tail = name.partition("-")
        alias = ALIASES.get(head)
        if alias and alias + dash + tail not in known:
            labels.append(alias + dash + tail)
        for label in labels:
            lines.append(f"            case {literal(label)}:")
        lines.append(f"                return decodeTable({class_name(lang)}.GZIP_BASE64);")
    lines.append("            default:")
    lines.append("                return null;")
    lines.append("        }")
    lines.append("    }")
    lines.extend([
        "",
        "    private static String[] keys() {",
        "        SoftReference<String[]> ref = cachedKeys;",
        "        String[] loaded = ref != null ? ref.get() : null;",
        "        if (loaded != null) {",
        "            return loaded;",
        "        }",
        f"        try (DataInputStream in = openStream({keys_cls_name}.GZIP_BASE64)) {{",
        "            int count = in.readInt();",
        "            String[] result = new String[count];",
        "            for (int i = 0; i < count; i++) {",
        "                result[i] = readString(in);",
        "            }",
        "            cachedKeys = new SoftReference<>(result);",
        "            return result;",
        "        } catch (IOException e) {",
        "            throw new IllegalStateException(\"Failed to decode L10n key table\", e);",
        "        }",
        "    }",
        "",
        "    private static Map<String, String> decodeTable(String[] chunks) {",
        "        String[] allKeys = keys();",
        "        try (DataInputStream in = openStream(chunks)) {",
        "            int count = in.readInt();",
        "            Map<String, String> table = new HashMap<>((int) (count / 0.75f) + 1);",
        "            for (int i = 0; i < count; i++) {",
        "                int keyIndex = in.readInt();",
        "                table.put(allKeys[keyIndex], readString(in));",
        "            }",
        "            return table;",
        "        } catch (IOException e) {",
        "            throw new IllegalStateException(\"Failed to decode L10n translation table\", e);",
        "        }",
        "    }",
        "",
        "    private static DataInputStream openStream(String[] chunks) throws IOException {",
        "        return new DataInputStream(new GZIPInputStream(new ByteArrayInputStream(decodeBase64(chunks))));",
        "    }",
        "",
        "    private static String readString(DataInputStream in) throws IOException {",
        "        int len = in.readInt();",
        "        byte[] bytes = new byte[len];",
        "        in.readFully(bytes);",
        "        return new String(bytes, StandardCharsets.UTF_8);",
        "    }",
        "",
        "    /** Pure-Java Base64 decoder so L10n works on API 23+ and in JVM static initializers. */",
        "    private static byte[] decodeBase64(String[] chunks) {",
        "        int totalChars = 0;",
        "        for (String chunk : chunks) {",
        "            totalChars += chunk.length();",
        "        }",
        "        int pad = 0;",
        "        if (totalChars >= 2) {",
        "            String last = chunks[chunks.length - 1];",
        "            if (!last.isEmpty() && last.charAt(last.length() - 1) == '=') {",
        "                pad++;",
        "                if (last.length() >= 2 && last.charAt(last.length() - 2) == '=') {",
        "                    pad++;",
        "                }",
        "            }",
        "        }",
        "        byte[] out = new byte[(totalChars / 4) * 3 - pad];",
        "        int outPos = 0;",
        "        int acc = 0;",
        "        int bits = 0;",
        "        for (String chunk : chunks) {",
        "            for (int i = 0, len = chunk.length(); i < len; i++) {",
        "                char c = chunk.charAt(i);",
        "                if (c == '=') {",
        "                    break;",
        "                }",
        "                int val = base64Value(c);",
        "                if (val < 0) {",
        "                    continue;",
        "                }",
        "                acc = (acc << 6) | val;",
        "                bits += 6;",
        "                if (bits >= 8) {",
        "                    bits -= 8;",
        "                    out[outPos++] = (byte) ((acc >> bits) & 0xFF);",
        "                }",
        "            }",
        "        }",
        "        return out;",
        "    }",
        "",
        "    private static int base64Value(char c) {",
        "        if (c >= 'A' && c <= 'Z') return c - 'A';",
        "        if (c >= 'a' && c <= 'z') return c - 'a' + 26;",
        "        if (c >= '0' && c <= '9') return c - '0' + 52;",
        "        if (c == '+') return 62;",
        "        if (c == '/') return 63;",
        "        return -1;",
        "    }",
        "}",
    ])

    folder = os.path.dirname(JAVA)
    os.makedirs(folder, exist_ok=True)
    write_java(JAVA, lines)
    keys_path = os.path.join(folder, keys_cls_name + ".java")
    write_java(keys_path, keys_lines)
    total = 0
    written = {os.path.basename(JAVA), os.path.basename(keys_path)}
    for lang in languages:
        total += len(tables[lang])
        path = os.path.join(folder, class_name(lang) + ".java")
        write_java(path, language_class(lang, tables[lang], key_index))
        written.add(os.path.basename(path))
    # A language whose table was removed must not leave its class behind.
    stem = os.path.splitext(os.path.basename(JAVA))[0]
    for name in os.listdir(folder):
        if name.startswith(stem) and name.endswith(".java") and name not in written:
            os.remove(os.path.join(folder, name))
    base = write_english_base(tables, os.path.join(L10N, ENGLISH_BASE + ".csv"))
    print(f"wrote {total} translations for {', '.join(languages)}, and {base} source strings to {ENGLISH_BASE}.csv")


if __name__ == "__main__":
    main()
