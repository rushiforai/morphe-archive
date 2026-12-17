/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.update;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The release notes of a patch bundle ({@code description} in {@code patches-bundle.json}, the
 * markdown semantic-release writes), parsed into sections of items for the update dialog.
 */
final class Changelog {
    private Changelog() { }

    enum Kind { FEAT, FIX, PERF, APP, WARN, OTHER }

    static final class Section {
        final Kind kind;
        /** The heading as written, without the leading {@code ###}; empty for items before any heading. */
        final String heading;
        final List<Item> items = new ArrayList<>();

        Section(Kind kind, String heading) {
            this.kind = kind;
            this.heading = heading;
        }
    }

    static final class Item {
        /** The {@code **scope:**} prefix without the colon, or null. */
        final String scope;
        String text;

        Item(String scope, String text) {
            this.scope = scope;
            this.text = text;
        }
    }

    private static final int MAX_ITEM = 4096;
    private static final Pattern REFERENCE = Pattern.compile(
            "#[0-9]{1,20}|[0-9a-f]{7,40}(?:[ \\t]*+,[ \\t]*+[0-9a-f]{7,40}){0,32}");

    static List<Section> parse(String markdown) {
        if (markdown == null) return Collections.emptyList();
        if (markdown.length() > 262144) markdown = markdown.substring(0, 262144);
        if (markdown.trim().isEmpty()) return Collections.emptyList();
        List<Section> sections = new ArrayList<>();
        Section current = null;
        Item last = null;
        for (String raw : markdown.split("\\r?\\n")) {
            String line = clean(raw.substring(0, Math.min(MAX_ITEM, raw.length()))).trim();
            if (line.isEmpty()) continue;
            if (line.charAt(0) == '#') {
                int level = 1;
                while (level < 6 && level < line.length() && line.charAt(level) == '#') level++;
                if (level <= 2) continue;
                String title = line.substring(level).trim();
                current = new Section(kindOf(title), title);
                sections.add(current);
                last = null;
                continue;
            }
            if (line.length() > 1 && (line.charAt(0) == '*' || line.charAt(0) == '-')
                    && Character.isWhitespace(line.charAt(1))) {
                if (current == null) {
                    current = new Section(Kind.OTHER, "");
                    sections.add(current);
                }
                last = item(line.substring(1).trim());
                if (!last.text.isEmpty() || last.scope != null) current.items.add(last);
                continue;
            }
            // A wrapped line continues the item above it.
            if (last != null && last.text.length() < MAX_ITEM) {
                String joined = (last.text + " " + line.replace("**", "")).trim();
                last.text = joined.substring(0, Math.min(joined.length(), MAX_ITEM));
            }
        }
        List<Section> filled = new ArrayList<>();
        for (Section section : sections) {
            if (!section.items.isEmpty()) filled.add(section);
        }
        return filled;
    }

    static Kind kindOf(String heading) {
        String lower = heading.toLowerCase(Locale.ROOT);
        // "Updated App Support": releases that add a new Zalo version (bump: commits).
        if (lower.contains("app support")) return Kind.APP;
        if (lower.contains("feat")) return Kind.FEAT;
        if (lower.contains("bug") || lower.contains("fix")) return Kind.FIX;
        if (lower.contains("perf") || lower.contains("improv")) return Kind.PERF;
        if (lower.contains("known") || lower.contains("breaking") || lower.contains("caution") || lower.contains("note")) {
            return Kind.WARN;
        }
        return Kind.OTHER;
    }

    private static Item item(String text) {
        int end = text.startsWith("**") ? text.indexOf(":**", 2) : -1;
        if (end > 2 && text.indexOf('*', 2) == end + 1) {
            return new Item(text.substring(2, end).trim(), text.substring(end + 3).replace("**", "").trim());
        }
        return new Item(null, text.replace("**", "").trim());
    }

    /** Parse a bounded line once, preserving unmatched delimiters. */
    private static String clean(String line) {
        StringBuilder out = new StringBuilder(line.length());
        int linkStart = -1;
        int refStart = -1;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '`') continue;
            if (ch == '[') linkStart = out.length();
            if (ch == ']' && linkStart >= 0 && i + 1 < line.length() && line.charAt(i + 1) == '(') {
                int close = line.indexOf(')', i + 2);
                if (close >= 0) {
                    out.deleteCharAt(linkStart);
                    if (refStart > linkStart) refStart--;
                    linkStart = -1;
                    i = close;
                    continue;
                }
            }
            if (ch == '(') refStart = out.length();
            if (ch == ')' && refStart >= 0) {
                if (REFERENCE.matcher(out.substring(refStart + 1).trim()).matches()) {
                    while (refStart > 0 && Character.isWhitespace(out.charAt(refStart - 1))) refStart--;
                    out.setLength(refStart);
                    linkStart = -1;
                    refStart = -1;
                    continue;
                }
                refStart = -1;
            }
            out.append(ch);
        }
        return out.toString();
    }
}
