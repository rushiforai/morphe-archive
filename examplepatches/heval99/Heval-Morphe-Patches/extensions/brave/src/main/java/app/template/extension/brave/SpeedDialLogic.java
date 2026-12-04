package app.template.extension.brave;

import java.util.ArrayList;
import java.util.List;

/** Android-free helpers of the bookmark speed dial (JVM tested). */
final class SpeedDialLogic {
    static final String FOLDER_URL_PREFIX = "chrome-native://bookmarks/folder/";
    static final int MIN_COLUMNS = 4;
    static final int MAX_COLUMNS = 8;
    static final int TILE_WIDTH_DP = 76;

    private static final int[] PALETTE = {
        0xFF5C6BC0, 0xFF26A69A, 0xFFEF5350, 0xFFAB47BC, 0xFF42A5F5,
        0xFFFF7043, 0xFF66BB6A, 0xFF8D6E63, 0xFFEC407A, 0xFF78909C,
    };

    private SpeedDialLogic() { }

    /** Tiles per row for the available width in dp: one per 76 dp, at least 4 and at most 8. */
    static int columns(int widthDp) {
        int n = widthDp / TILE_WIDTH_DP;
        if (n < MIN_COLUMNS) return MIN_COLUMNS;
        return Math.min(n, MAX_COLUMNS);
    }

    /** Host of a URL spec without "www.", or null (no scheme://host part). */
    static String hostOf(String spec) {
        if (spec == null) return null;
        int scheme = spec.indexOf("://");
        if (scheme <= 0) return null;
        int start = scheme + 3;
        int end = spec.length();
        for (int i = start; i < spec.length(); i++) {
            char c = spec.charAt(i);
            if (c == '/' || c == '?' || c == '#') {
                end = i;
                break;
            }
        }
        String authority = spec.substring(start, end);
        int at = authority.lastIndexOf('@');
        if (at >= 0) authority = authority.substring(at + 1);
        if (authority.startsWith("[")) {
            int close = authority.indexOf(']');
            authority = close > 0 ? authority.substring(0, close + 1) : authority;
        } else {
            int colon = authority.indexOf(':');
            if (colon >= 0) authority = authority.substring(0, colon);
        }
        authority = authority.toLowerCase(java.util.Locale.ROOT);
        if (authority.startsWith("www.")) authority = authority.substring(4);
        return authority.isEmpty() ? null : authority;
    }

    /** The letter on a fallback tile: the first letter or digit of the host, else of the title, else "?". */
    static String letterFor(String title, String spec) {
        String host = hostOf(spec);
        String letter = firstLetter(host);
        if (letter == null) letter = firstLetter(title);
        return letter == null ? "?" : letter;
    }

    private static String firstLetter(String s) {
        if (s == null) return null;
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            if (Character.isLetterOrDigit(cp)) {
                return new String(Character.toChars(cp)).toUpperCase(java.util.Locale.ROOT);
            }
            i += Character.charCount(cp);
        }
        return null;
    }

    /** A stable palette colour for a key (host or title). */
    static int colorFor(String key) {
        int h = key == null ? 0 : key.hashCode();
        return PALETTE[(h & 0x7fffffff) % PALETTE.length];
    }

    /** The bookmark manager URL that opens one folder (BookmarkId.toString() is the folder part). */
    static String folderUrl(String folderId) {
        return FOLDER_URL_PREFIX + folderId;
    }

    /** The title shown under a tile: the bookmark title, else the host, else the URL. */
    static String tileTitle(String title, String spec) {
        if (title != null && !title.trim().isEmpty()) return title.trim();
        String host = hostOf(spec);
        if (host != null) return host;
        return spec == null ? "" : spec;
    }

    /**
     * The folders opened below the root (Mobile bookmarks). The root itself is never on the stack,
     * so going up can never leave it.
     */
    static final class FolderPath {
        private static final int MAX_DEPTH = 64;
        private final List<Object> ids = new ArrayList<>();
        private final List<String> titles = new ArrayList<>();
        private Object root;

        /** Starts over at a (new) root; the same root keeps the opened folders. */
        void setRoot(Object newRoot) {
            if (root == null ? newRoot == null : root.equals(newRoot)) return;
            root = newRoot;
            ids.clear();
            titles.clear();
        }

        Object root() {
            return root;
        }

        boolean atRoot() {
            return ids.isEmpty();
        }

        Object current() {
            return ids.isEmpty() ? root : ids.get(ids.size() - 1);
        }

        String currentTitle() {
            return titles.isEmpty() ? null : titles.get(titles.size() - 1);
        }

        void open(Object folderId, String title) {
            if (folderId == null || ids.size() >= MAX_DEPTH) return;
            ids.add(folderId);
            titles.add(title == null ? "" : title);
        }

        /** One level up; at the root nothing changes. */
        void up() {
            if (ids.isEmpty()) return;
            ids.remove(ids.size() - 1);
            titles.remove(titles.size() - 1);
        }

        /** Drops back to the root (e.g. the opened folder was deleted). */
        void reset() {
            ids.clear();
            titles.clear();
        }

        int depth() {
            return ids.size();
        }
    }
}
