package app.template.extension.zalo.vault;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** One object in the bucket and what this phone knows about it ({@link VaultCatalog}). */
final class VaultEntry {
    /** What charts show, in the order and colours of {@link VaultCharts}. */
    enum Kind { VIDEO, PHOTO, FILE, VOICE, MESSAGES, UNKNOWN }

    String key;
    /** On the server, so encrypted size. */
    long size;
    long uploadedAt;
    int type = VaultContent.UNKNOWN;
    String owner;
    String gid;
    /** Conversation name; null when unknown. */
    String name;
    /** Of a conversation behind Zalo's hidden-chat PIN: shown like one that is not known. */
    boolean hidden;
    long sentAt;
    /** Where this phone has or had the file. */
    String path;
    /** A document's name as it was sent; null for anything else. */
    String title;
    /** Zalo's messages were searched for it. */
    boolean searched;

    boolean hasChat() {
        return owner != null && !hidden;
    }

    long time() {
        return sentAt > 0 ? sentAt : uploadedAt;
    }

    Kind kind() {
        switch (type) {
            case VaultContent.VIDEO: return Kind.VIDEO;
            case 3: case 4: return Kind.PHOTO;
            case VaultContent.FILE: return Kind.FILE;
            case VaultContent.VOICE: return Kind.VOICE;
            case VaultContent.MESSAGES: return Kind.MESSAGES;
            default: return Kind.UNKNOWN;
        }
    }

    /**
     * The document's own name; for photos, videos and voice, which have none, and for hidden chats, the date. Safe as a
     * file name: the sender chose it. {@code extension} is for when no name tells it; may be null.
     */
    String fileName(String extension) {
        String base = path == null ? "" : path.substring(path.lastIndexOf('/') + 1);
        if (kind() == Kind.FILE && !hidden) {
            String name = title == null || title.trim().isEmpty() ? base : title;
            name = name.replaceAll("[/\\\\:*?\"<>|\\p{Cntrl}\\p{Cf}]", "_").trim().replaceFirst("^\\.+", "");
            if (!name.isEmpty()) return name;
        }
        int dot = base.lastIndexOf('.');
        if (extension == null && dot > 0) extension = base.substring(dot + 1);
        return "zalo-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date(time()))
            + (extension == null ? "" : '.' + extension);
    }
}
