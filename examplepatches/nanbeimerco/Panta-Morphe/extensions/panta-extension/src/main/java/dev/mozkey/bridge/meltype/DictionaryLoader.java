// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Loads Meltype detection dictionaries from a bundled ZIP stream or directory.
 * Ported from Meltype's DictionarySource.
 */
public final class DictionaryLoader {
    private final Map<String, String> files;

    private DictionaryLoader(Map<String, String> files) {
        this.files = files;
    }

    public static DictionaryLoader fromZipStream(InputStream in) throws IOException {
        Map<String, String> map = new HashMap<>();
        byte[] buf = new byte[16384];
        try (ZipInputStream zin = new ZipInputStream(in)) {
            ZipEntry entry;
            while ((entry = zin.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                String name = entry.getName();
                int slash = name.lastIndexOf('/');
                if (slash >= 0) name = name.substring(slash + 1);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                int n;
                while ((n = zin.read(buf)) > 0) out.write(buf, 0, n);
                map.put(name, new String(out.toByteArray(), StandardCharsets.UTF_8));
            }
        }
        return new DictionaryLoader(map);
    }

    public static DictionaryLoader fromZipFile(File zipFile) throws IOException {
        try (InputStream in = new FileInputStream(zipFile)) {
            return fromZipStream(in);
        }
    }

    public static DictionaryLoader fromDirectory(File dir) throws IOException {
        String[] names = {
            "english-words.txt", "english.txt", "english-readable.txt", "english-prefixes.txt",
            "japanese.txt", "propernouns.txt", "brands.txt", "countries.txt",
            "readings.txt", "readings-extra.txt", "readings-rare.txt",
            "katakana.txt", "names.txt", "counters.txt", "phrases.txt"
        };
        Map<String, String> map = new HashMap<>();
        byte[] buf = new byte[16384];
        for (String name : names) {
            File f = new File(dir, name);
            if (!f.isFile()) continue;
            ByteArrayOutputStream out = new ByteArrayOutputStream((int) f.length());
            try (InputStream in = new FileInputStream(f)) {
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            map.put(name, new String(out.toByteArray(), StandardCharsets.UTF_8));
        }
        return new DictionaryLoader(map);
    }

    public String read(String name) {
        String s = files.get(name);
        if (s == null) throw new IllegalStateException("Missing Meltype dictionary: " + name);
        return s;
    }

    public static List<String> dataLines(String text) {
        List<String> out = new ArrayList<>();
        int len = text.length();
        for (int at = 0; at < len; ) {
            int end = text.indexOf('\n', at);
            if (end < 0) end = len;
            int lineEnd = end;
            if (lineEnd > at && text.charAt(lineEnd - 1) == '\r') lineEnd--;
            if (lineEnd > at && text.charAt(at) != '#') {
                out.add(text.substring(at, lineEnd));
            }
            at = end + 1;
        }
        return out;
    }

    public static List<String> linesWithoutComments(String text) {
        List<String> out = new ArrayList<>();
        int len = text.length();
        for (int at = 0; at < len; ) {
            int end = text.indexOf('\n', at);
            if (end < 0) end = len;
            int hash = text.indexOf('#', at);
            int lineEnd = (hash >= 0 && hash < end) ? hash : end;
            out.add(text.substring(at, lineEnd));
            at = end + 1;
        }
        return out;
    }

    public static List<String> parseWords(String text) {
        List<String> out = new ArrayList<>();
        for (String line : linesWithoutComments(text)) {
            int len = line.length();
            int i = 0;
            while (i < len) {
                while (i < len && isSep(line.charAt(i))) i++;
                int start = i;
                while (i < len && !isSep(line.charAt(i))) i++;
                if (i > start) {
                    String word = line.substring(start, i).trim().toLowerCase(Locale.ROOT);
                    if (!word.isEmpty() && Chars.allAsciiLower(word)) out.add(word);
                }
            }
        }
        return out;
    }

    private static boolean isSep(char c) {
        return c == ' ' || c == '\t' || c == '\r' || c == ',';
    }
}
