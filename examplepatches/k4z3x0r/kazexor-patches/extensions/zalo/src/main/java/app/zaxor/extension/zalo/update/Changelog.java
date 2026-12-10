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
import java.util.regex.Matcher;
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

    private static final Pattern LINK = Pattern.compile("\\[([^\\]]*)\\]\\([^)]*\\)");
    private static final Pattern PR_REF = Pattern.compile("\\s*\\(#\\d+\\)");
    /** A commit reference left after link removal, e.g. {@code (af52017)} or {@code (af52017, 1b2c3d4)}. */
    private static final Pattern COMMIT_REF = Pattern.compile("\\s*\\(\\s*[0-9a-f]{7,40}(\\s*,\\s*[0-9a-f]{7,40})*\\s*\\)");
    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s*(.*)$");
    private static final Pattern BULLET = Pattern.compile("^[*-]\\s+(.*)$");
    private static final Pattern SCOPE = Pattern.compile("^\\*\\*([^*]+?):\\*\\*\\s*(.*)$");

    static List<Section> parse(String markdown) {
        if (markdown == null || markdown.trim().isEmpty()) return Collections.emptyList();
        List<Section> sections = new ArrayList<>();
        Section current = null;
        Item last = null;
        for (String raw : markdown.split("\\r?\\n")) {
            String line = clean(raw).trim();
            if (line.isEmpty()) continue;
            Matcher heading = HEADING.matcher(line);
            if (heading.matches()) {
                // # and ## carry the version title, already shown by the dialog.
                if (heading.group(1).length() <= 2) continue;
                String title = heading.group(2).trim();
                current = new Section(kindOf(title), title);
                sections.add(current);
                last = null;
                continue;
            }
            Matcher bullet = BULLET.matcher(line);
            if (bullet.matches()) {
                if (current == null) {
                    current = new Section(Kind.OTHER, "");
                    sections.add(current);
                }
                last = item(bullet.group(1).trim());
                if (!last.text.isEmpty() || last.scope != null) current.items.add(last);
                continue;
            }
            // A wrapped line continues the item above it.
            if (last != null) last.text = (last.text + " " + line.replace("**", "")).trim();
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
        Matcher scope = SCOPE.matcher(text);
        if (scope.matches()) return new Item(scope.group(1).trim(), scope.group(2).replace("**", "").trim());
        return new Item(null, text.replace("**", "").trim());
    }

    /** Links to their text, backticks and PR/commit references removed. */
    private static String clean(String line) {
        String text = LINK.matcher(line).replaceAll("$1");
        text = text.replace("`", "");
        text = PR_REF.matcher(text).replaceAll("");
        return COMMIT_REF.matcher(text).replaceAll("");
    }
}
