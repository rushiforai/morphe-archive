package app.template.extension.zalo.vault;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

import app.template.extension.zalo.photo.JxlImage;

/** What a decrypted object is, from its first bytes: objects have no name or type of their own. */
final class VaultContent {
    private VaultContent() { }

    /** Zalo's media types, as in {@link ZVault#isMediaType}. */
    static final int PHOTO = 3;
    static final int VOICE = 6;
    static final int VIDEO = 19;
    static final int FILE = 22;
    /** Not looked at yet. */
    static final int UNKNOWN = 0;
    /** Belongs to the message backup, or might: never offered for deletion. */
    static final int MESSAGES = -1;

    /** The type of the object that starts with {@code head}; {@link #MESSAGES} whenever that cannot be ruled out. */
    static int typeOf(byte[] head) {
        if (head.length == 0 || isMessageBackup(head)) return MESSAGES;
        switch (extension(head)) {
            case "jpg": case "png": case "gif": case "webp": case "heic": case "jxl": return PHOTO;
            case "mp4": return VIDEO;
            case "m4a": case "aac": case "amr": case "ogg": case "mp3": case "wav": return VOICE;
            default: return FILE;
        }
    }

    /** {@link TextPack} packs (gzip, version, record kind) and the JSON lists that {@link TextBackup} writes. */
    private static boolean isMessageBackup(byte[] head) {
        if (head[0] == '{') {
            String text = new String(head, 0, Math.min(head.length, 4096), StandardCharsets.UTF_8);
            return text.contains("\"v\"") && (text.contains("\"logs\"") || text.contains("\"next\""));
        }
        if (head.length < 2 || (head[0] & 0xFF) != 0x1F || (head[1] & 0xFF) != 0x8B) return false;
        try (GZIPInputStream in = new GZIPInputStream(new ByteArrayInputStream(head))) {
            int version = in.read();
            int kind = in.read();
            return version <= 1 && kind <= TextPack.CHAT_DELETED;
        } catch (IOException unreadable) {
            return true;
        }
    }

    /** File name extension without the dot; "bin" when the content is not recognised. */
    static String extension(byte[] head) {
        if (starts(head, 0, 0xFF, 0xD8, 0xFF)) return "jpg";
        if (JxlImage.matches(head)) return "jxl";
        if (starts(head, 0, 0x89, 'P', 'N', 'G')) return "png";
        if (starts(head, 0, 'G', 'I', 'F', '8')) return "gif";
        if (starts(head, 0, 'R', 'I', 'F', 'F')) {
            return starts(head, 8, 'W', 'E', 'B', 'P') ? "webp" : starts(head, 8, 'W', 'A', 'V', 'E') ? "wav" : "bin";
        }
        if (starts(head, 4, 'f', 't', 'y', 'p')) {
            if (starts(head, 8, 'h', 'e', 'i') || starts(head, 8, 'm', 'i', 'f', '1')) return "heic";
            return starts(head, 8, 'M', '4', 'A') ? "m4a" : "mp4";
        }
        if (starts(head, 0, '#', '!', 'A', 'M', 'R')) return "amr";
        if (starts(head, 0, 'O', 'g', 'g', 'S')) return "ogg";
        if (starts(head, 0, 'I', 'D', '3')) return "mp3";
        if (head.length > 1 && (head[0] & 0xFF) == 0xFF) {
            if ((head[1] & 0xF6) == 0xF0) return "aac";
            if ((head[1] & 0xE0) == 0xE0) return "mp3";
        }
        if (starts(head, 0, '%', 'P', 'D', 'F')) return "pdf";
        if (starts(head, 0, 'P', 'K', 3, 4)) return "zip";
        return "bin";
    }

    private static boolean starts(byte[] head, int offset, int... magic) {
        if (head.length < offset + magic.length) return false;
        for (int index = 0; index < magic.length; index++) {
            if ((head[offset + index] & 0xFF) != magic[index]) return false;
        }
        return true;
    }
}
