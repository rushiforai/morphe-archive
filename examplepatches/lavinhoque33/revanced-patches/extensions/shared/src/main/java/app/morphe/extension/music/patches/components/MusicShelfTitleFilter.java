/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.music.patches.components;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.patches.components.Filter;
import app.morphe.extension.shared.patches.components.StringFilterGroup;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.utils.Logger;

/**
 * Hides Home shelves that are told apart by the title of their header.
 * <p>
 * Keep listening, Live performances, Recaps, Shows for you, Albums for you and Ask for music are served in
 * the same Litho templates as every other shelf (grid, list, horizontal), so the template name cannot name them.
 * The header of such a shelf is part of the shelf's own root cell: its buffer holds the header template
 * (for example {@code music_shelf_header.eml-fe}) followed by the localized title. The title is the only thing
 * that is specific to the shelf, and the server localizes it without an app string resource, so the titles
 * below are the English ones. A device in another language keeps these shelves.
 * <p>
 * Only the root cell of a shelf is removed, never its items, and only when the title is a whole string of the
 * header area. A string is a whole string when the byte(s) before it hold its exact length, which is how both
 * protocol buffers (length byte) and FlatBuffers (little endian 32 bit length) store it. A song with the same
 * name inside another shelf is therefore not mistaken for a header.
 */
@SuppressWarnings("unused")
public final class MusicShelfTitleFilter extends Filter {
    /**
     * Every Litho root cell path is its identifier followed by this suffix.
     */
    private static final String ROOT_CELL_SUFFIX = "|CellType|";

    /**
     * Name part shared by the shelf header templates ({@code music_shelf_header}, {@code shelf_header}, ...).
     */
    private static final byte[] SHELF_HEADER_MARKER = "shelf_header".getBytes(StandardCharsets.US_ASCII);

    /**
     * How far from the header template name its title is searched. Protocol buffers put the title right
     * behind the template name; the range before it covers FlatBuffers, which can store it the other way round.
     */
    private static final int HEADER_BYTES_BEFORE = 512;
    private static final int HEADER_BYTES_AFTER = 1024;

    /**
     * A length byte is only the exact length of a string below this size.
     */
    private static final int MAX_TITLE_LENGTH = 127;

    /**
     * Titles of every path group. Read only after construction.
     */
    private final Map<StringFilterGroup, byte[][]> titlesByGroup = new IdentityHashMap<>();

    public MusicShelfTitleFilter() {
        List<StringFilterGroup> groups = new ArrayList<>();

        groups.add(addShelf(Settings.HIDE_ALBUMS_FOR_YOU_SHELF, "Albums for you"));
        groups.add(addShelf(Settings.HIDE_ASK_FOR_MUSIC_SHELF, "Ask for music"));
        groups.add(addShelf(Settings.HIDE_KEEP_LISTENING_SHELF, "Keep listening"));
        groups.add(addShelf(Settings.HIDE_LIVE_PERFORMANCES_SHELF, "Live performances"));
        groups.add(addShelf(Settings.HIDE_RECAPS_SHELF, "Recaps"));
        groups.add(addShelf(Settings.HIDE_SHOWS_FOR_YOU_SHELF, "Shows for you"));

        addPathCallbacks(groups.toArray(new StringFilterGroup[0]));
    }

    private StringFilterGroup addShelf(BooleanSetting setting, String... titles) {
        byte[][] titleBytes = new byte[titles.length][];
        for (int i = 0; i < titles.length; i++) {
            titleBytes[i] = titles[i].getBytes(StandardCharsets.UTF_8);
            if (titleBytes[i].length > MAX_TITLE_LENGTH) {
                throw new IllegalArgumentException("Shelf title is too long: " + titles[i]);
            }
        }

        // The root cell is told by its path, so only its suffix is searched.
        StringFilterGroup group = new StringFilterGroup(setting, ROOT_CELL_SUFFIX);
        titlesByGroup.put(group, titleBytes);

        return group;
    }

    @Override
    public boolean isFiltered(Object contextSource, String identifier, String accessibility, String path,
                              byte[] buffer, StringFilterGroup matchedGroup, FilterContentType contentType,
                              int contentIndex) {
        return isShelfWithTitle(identifier, path, buffer, matchedGroup);
    }

    @Override
    public boolean isFiltered(String path, String identifier, String allValue, byte[] buffer,
                              StringFilterGroup matchedGroup, FilterContentType contentType, int contentIndex) {
        return isShelfWithTitle(identifier, path, buffer, matchedGroup);
    }

    private boolean isShelfWithTitle(String identifier, String path, byte[] buffer, StringFilterGroup group) {
        // Descendants inherit the identifier of the shelf. Drop the root cell, not its individual items.
        if (!isRootCell(identifier, path)) {
            return false;
        }

        byte[][] titles = titlesByGroup.get(group);
        if (titles == null || buffer == null) {
            return false;
        }

        int headerIndex = indexOf(buffer, SHELF_HEADER_MARKER, 0);
        if (headerIndex < 0) {
            return false;
        }

        int from = Math.max(0, headerIndex - HEADER_BYTES_BEFORE);
        int to = Math.min(buffer.length, headerIndex + HEADER_BYTES_AFTER);
        for (byte[] title : titles) {
            if (containsWholeString(buffer, from, to, title)) {
                Logger.printDebug(() -> "Shelf header title matched: " + new String(title, StandardCharsets.UTF_8)
                        + " identifier: " + identifier);
                return true;
            }
        }

        return false;
    }

    private static boolean isRootCell(String identifier, String path) {
        return path.length() == identifier.length() + ROOT_CELL_SUFFIX.length()
                && path.startsWith(identifier)
                && path.endsWith(ROOT_CELL_SUFFIX);
    }

    private static int indexOf(byte[] buffer, byte[] pattern, int fromIndex) {
        final int last = buffer.length - pattern.length;
        for (int i = fromIndex; i <= last; i++) {
            if (matchesAt(buffer, i, pattern)) {
                return i;
            }
        }

        return -1;
    }

    private static boolean matchesAt(byte[] buffer, int index, byte[] pattern) {
        for (int i = 0; i < pattern.length; i++) {
            if (buffer[index + i] != pattern[i]) {
                return false;
            }
        }

        return true;
    }

    /**
     * @return If a string with exactly this text, and not a longer one that ends or starts with it,
     * is stored in {@code [from, to)} of the buffer.
     */
    private static boolean containsWholeString(byte[] buffer, int from, int to, byte[] text) {
        final int last = to - text.length;
        for (int i = Math.max(from, 1); i <= last; i++) {
            if (buffer[i] == text[0] && matchesAt(buffer, i, text) && hasLengthPrefix(buffer, i, text.length)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Protocol buffers store a string behind its length (one byte below 128).
     * FlatBuffers store it behind a little endian 32 bit length.
     */
    private static boolean hasLengthPrefix(byte[] buffer, int stringIndex, int length) {
        if ((buffer[stringIndex - 1] & 0xFF) == length) {
            return true;
        }

        return stringIndex >= 4
                && (buffer[stringIndex - 4] & 0xFF) == length
                && buffer[stringIndex - 3] == 0
                && buffer[stringIndex - 2] == 0
                && buffer[stringIndex - 1] == 0;
    }
}
