package app.tikkamasalla.stremio.subs;

import java.io.File;
import java.util.ArrayDeque;
import java.util.Locale;

/**
 * Pure logic of "Subtitle font folder" (no Android types, unit-tested on the host): the fontconfig file,
 * the document-tree id to file path mapping and the font file scan.
 */
public final class SubFontsCore {
    private SubFontsCore() {}

    /** Font directories that the libraries' built-in fontconfig fallback lists; a custom file must repeat them. */
    public static final String[] SYSTEM_DIRS = {"/system/fonts", "/product/fonts"};
    /** Scan caps for the folder readout (the native side scans on its own). */
    public static final int SCAN_MAX_ENTRIES = 5000;
    public static final int SCAN_MAX_DEPTH = 8;

    public static String xmlEscape(String s) {
        StringBuilder b = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': b.append("&amp;"); break;
                case '<': b.append("&lt;"); break;
                case '>': b.append("&gt;"); break;
                case '"': b.append("&quot;"); break;
                case '\'': b.append("&apos;"); break;
                default:
                    // XML 1.0 forbids most control characters; a path never needs them.
                    if (c < 0x20 && c != '\t') continue;
                    b.append(c);
            }
        }
        return b.toString();
    }

    /**
     * fonts.conf for libass' fontconfig provider (mpv, ExoPlayer libass, VLC): the system font dirs, the
     * user folder (null = none) and a writable cache dir. fontconfig scans every dir recursively.
     */
    public static String buildFontsConf(String userDir, String cacheDir) {
        StringBuilder b = new StringBuilder();
        b.append("<?xml version=\"1.0\"?>\n<fontconfig>\n");
        for (String d : SYSTEM_DIRS) b.append("  <dir>").append(xmlEscape(d)).append("</dir>\n");
        if (userDir != null && !userDir.isEmpty()) {
            b.append("  <dir>").append(xmlEscape(userDir)).append("</dir>\n");
        }
        if (cacheDir != null && !cacheDir.isEmpty()) {
            b.append("  <cachedir>").append(xmlEscape(cacheDir)).append("</cachedir>\n");
        }
        b.append("</fontconfig>\n");
        return b.toString();
    }

    /**
     * Maps a document id of the external-storage provider (DocumentsContract.getTreeDocumentId) to a real
     * path: "primary:Fonts" -> &lt;primaryRoot&gt;/Fonts, "1234-ABCD:X" -> /storage/1234-ABCD/X,
     * "home:X" -> &lt;primaryRoot&gt;/Documents/X. Anything else -> null.
     */
    public static String treeDocIdToPath(String docId, String primaryRoot) {
        if (docId == null) return null;
        int colon = docId.indexOf(':');
        if (colon <= 0) return null;
        String volume = docId.substring(0, colon);
        String rel = docId.substring(colon + 1);
        while (rel.startsWith("/")) rel = rel.substring(1);
        while (rel.endsWith("/")) rel = rel.substring(0, rel.length() - 1);
        if (rel.contains("..")) return null;
        String base;
        if ("primary".equalsIgnoreCase(volume)) {
            if (primaryRoot == null || primaryRoot.isEmpty()) return null;
            base = trimSlash(primaryRoot);
        } else if ("home".equalsIgnoreCase(volume)) {
            if (primaryRoot == null || primaryRoot.isEmpty()) return null;
            base = trimSlash(primaryRoot) + "/Documents";
        } else if (volume.matches("[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}")) {
            base = "/storage/" + volume.toUpperCase(Locale.ROOT);
        } else {
            return null;
        }
        return rel.isEmpty() ? base : base + "/" + rel;
    }

    private static String trimSlash(String p) {
        while (p.length() > 1 && p.endsWith("/")) p = p.substring(0, p.length() - 1);
        return p;
    }

    /** Normalizes a typed path: trims, drops trailing slashes; null if not absolute. */
    public static String normalizePath(String p) {
        if (p == null) return null;
        p = p.trim();
        if (p.isEmpty() || !p.startsWith("/")) return null;
        return trimSlash(p);
    }

    public static boolean isFontName(String name) {
        if (name == null) return false;
        String n = name.toLowerCase(Locale.ROOT);
        return n.endsWith(".ttf") || n.endsWith(".otf") || n.endsWith(".ttc") || n.endsWith(".otc");
    }

    /** Result of a capped recursive scan. */
    public static final class Scan {
        public int fonts;
        public int visited;
        public boolean capped;
        public boolean readable;
    }

    /** Counts font files below dir (recursive, at most SCAN_MAX_ENTRIES entries and SCAN_MAX_DEPTH levels). */
    public static Scan scan(File dir) {
        Scan s = new Scan();
        if (dir == null || !dir.isDirectory()) return s;
        File[] top = dir.listFiles();
        if (top == null) return s;
        s.readable = true;
        ArrayDeque<Object[]> todo = new ArrayDeque<>();
        todo.add(new Object[] {dir, 0});
        boolean first = true;
        while (!todo.isEmpty()) {
            Object[] e = todo.poll();
            File d = (File) e[0];
            int depth = (Integer) e[1];
            File[] list = first ? top : d.listFiles();
            first = false;
            if (list == null) continue;
            for (File f : list) {
                if (++s.visited > SCAN_MAX_ENTRIES) {
                    s.capped = true;
                    return s;
                }
                if (f.isDirectory()) {
                    if (depth + 1 <= SCAN_MAX_DEPTH) todo.add(new Object[] {f, depth + 1});
                    else s.capped = true;
                } else if (isFontName(f.getName())) {
                    s.fonts++;
                }
            }
        }
        return s;
    }
}
