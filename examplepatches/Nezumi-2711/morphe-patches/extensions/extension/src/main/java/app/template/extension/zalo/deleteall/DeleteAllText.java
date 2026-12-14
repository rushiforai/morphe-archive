package app.template.extension.zalo.deleteall;

/**
 * Vietnamese and English texts of the Delete all media patch, chosen by Zalo's own language setting.
 * Pure string logic, no Android classes, so it is unit tested.
 */
final class DeleteAllText {
    private DeleteAllText() { }

    /** The Media Store tabs the action exists on. */
    enum Tab {
        MEDIA, LINK, FILE, VOICE;

        /** Maps the name of Zalo's media type enum constant ({@code MEDIA_STORE_TYPE_*}); null when unsupported. */
        static Tab ofType(String typeName) {
            if (typeName == null) return null;
            switch (typeName) {
                case "MEDIA_STORE_TYPE_MEDIA": return MEDIA;
                case "MEDIA_STORE_TYPE_LINK": return LINK;
                case "MEDIA_STORE_TYPE_FILE": return FILE;
                case "MEDIA_STORE_TYPE_VOICE": return VOICE;
                default: return null;
            }
        }
    }

    /** The menu item label of [tab]. */
    static String label(Tab tab, boolean vi) {
        switch (tab) {
            case LINK: return vi ? "Xóa tất cả link" : "Delete all links";
            case FILE: return vi ? "Xóa tất cả file" : "Delete all files";
            case VOICE: return vi ? "Xóa tất cả tin nhắn thoại" : "Delete all voice messages";
            default: return vi ? "Xóa tất cả ảnh/video" : "Delete all photos & videos";
        }
    }

    private static String noun(Tab tab, boolean vi) {
        switch (tab) {
            case LINK: return vi ? "link" : "links";
            case FILE: return vi ? "file" : "files";
            case VOICE: return vi ? "tin nhắn thoại" : "voice messages";
            default: return vi ? "ảnh/video" : "photos & videos";
        }
    }

    /** The active Media tab filter ({@code ega} constant name). */
    static String filter(String egaName, boolean vi) {
        if ("FILTER_BY_PHOTO".equals(egaName)) return vi ? "Chỉ ảnh" : "Photos only";
        if ("FILTER_BY_VIDEO".equals(egaName)) return vi ? "Chỉ video" : "Videos only";
        if ("FILTER_BY_SENDER".equals(egaName)) return vi ? "Theo người gửi" : "By sender";
        return vi ? "Tất cả" : "All";
    }

    static String confirmTitle(Tab tab, boolean vi) {
        return label(tab, vi);
    }

    static String confirmMessage(Tab tab, String egaName, int count, boolean vi) {
        String filter = filter(egaName, vi);
        if (vi) {
            return "Xóa " + count + " " + noun(tab, true) + " khỏi cuộc trò chuyện này?\n"
                + "Bộ lọc: " + filter + "\n\n"
                + "Các tin nhắn này sẽ bị xóa khỏi cuộc trò chuyện (chỉ xóa ở phía bạn). "
                + "Không thể hoàn tác.";
        }
        return "Delete " + count + " " + noun(tab, false) + " from this chat?\n"
            + "Filter: " + filter + "\n\n"
            + "These messages will be deleted from the chat (only on your side). "
            + "This cannot be undone.";
    }

    static String delete(boolean vi) { return vi ? "Xóa" : "Delete"; }

    static String cancel(boolean vi) { return vi ? "Hủy" : "Cancel"; }

    static String progress(int done, int total, boolean vi) {
        return (vi ? "Đang xóa " : "Deleting ") + done + "/" + total;
    }

    static String stopped(int done, int total, boolean vi) {
        return vi ? "Đã xóa " + done + "/" + total + " mục" : "Deleted " + done + "/" + total + " items";
    }

    static String finished(int total, boolean vi) {
        return vi ? "Đã xóa " + total + " mục" : "Deleted " + total + " items";
    }

    static String nothingToDelete(boolean vi) {
        return vi ? "Không có mục nào để xóa" : "Nothing to delete";
    }

    static String loadFailed(boolean vi) {
        return vi ? "Không thể đọc danh sách mục" : "Could not read the list of items";
    }
}
