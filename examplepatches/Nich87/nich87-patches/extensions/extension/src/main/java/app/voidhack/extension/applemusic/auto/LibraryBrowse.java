package app.voidhack.extension.applemusic.auto;

import java.util.List;

public final class LibraryBrowse {
    private LibraryBrowse() {}

    static boolean enabled() {
        return false;
    }

    public static boolean isCollection(List<?> parent, int type) {
        return parent != null && parent.size() >= 2 && "__AUTO_ROOT__".equals(parent.get(0))
                && "library".equals(parent.get(1)) && (type == 3 || type == 5 || type == 6);
    }

    public static int collectionType(List<?> path) {
        if (path == null || path.size() < 3) return 0;
        Object leaf = path.get(path.size() - 1);
        if (!(leaf instanceof String id)) return 0;
        int type = typeOf(id);
        return isCollection(path, type) ? type : 0;
    }

    static int typeOf(String id) {
        if (id.length() < 3 || id.charAt(1) != '-') return 0;
        int type = id.charAt(0) - '0';
        if (type != 3 && type != 5 && type != 6) return 0;
        try {
            Long.parseLong(id.substring(2));
            return type;
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    public static long persistentId(List<?> path) {
        return Long.parseLong(((String) path.get(path.size() - 1)).substring(2));
    }

    public static boolean downloaded(List<?> path) {
        return path.contains("offline_content");
    }
}
