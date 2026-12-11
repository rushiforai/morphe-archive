package app.template.extension.zalo.export;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTML layout of an exported chat: file name, page head, header, one bubble per message, day separators and
 * the placeholders for non-text messages. Android-free so it is unit tested on the JVM; {@link ExportMessages}
 * fills {@link Entry} from Zalo's message objects and {@link ExportJob} adds the photos.
 */
final class ExportFormat {
    private ExportFormat() { }

    // vv3.p, Zalo's content type (r9g's message-type table and vv3's own checks); 0 is a plain text message.
    static final int TEXT = 0;
    static final int DOODLE = 2;
    static final int PHOTO = 3;
    static final int PHOTO_ALT = 4;
    static final int VOICE = 6;
    static final int STICKER = 10;
    /** "chat.recommended": links, contact cards and call records, told apart by {@link Entry#action}. */
    static final int RECOMMENDED = 12;
    static final int LIST_ACTION = 15;
    static final int LOCATION = 18;
    static final int VIDEO = 19;
    /** System / info notice (group changes, call ended, ...): {@code vv3.a4()}. */
    static final int SYSTEM = 20;
    static final int ECARD = 21;
    static final int FILE = 22;
    static final int GIF = 23;
    static final int WEB_CONTENT = 24;
    static final int LIVE_VIDEO = 25;
    static final int POLL = 26;
    static final int VIDEO_MEMO = 28;
    static final int THEME = 29;
    static final int PHOTO_GROUP = 31;
    static final int LIVE_LOCATION = 32;
    /** Recalled (deleted for everyone) message whose content is gone. */
    static final int RECALLED = 36;
    static final int MESSAGE_UPDATE = 44;
    static final int DECRYPT_FAILED_A = 51;
    static final int DECRYPT_FAILED_B = 52;
    static final int WEB_CONTENT_V2 = 53;

    private static final int QUOTE_LIMIT = 80;
    private static final int FILE_NAME_LIMIT = 60;
    private static final Pattern URL = Pattern.compile("https?://[^\\s<>\"']+");
    private static final String CSS = "body{margin:0;background:#e2e9f1;color:#081b3a;"
        + "font:15px/1.4 system-ui,-apple-system,'Segoe UI',Roboto,sans-serif}"
        + "header{background:#fff;padding:16px;border-bottom:1px solid #d6dbe1}"
        + "header h1{margin:0 0 8px;font-size:18px}header p{margin:2px 0;color:#5a6981;font-size:13px}"
        + "main{max-width:720px;margin:0 auto;padding:8px 12px 24px}"
        + ".day{text-align:center;margin:16px 0 8px}"
        + ".day span{background:#c3ccd7;color:#fff;border-radius:10px;padding:2px 10px;font-size:12px}"
        + ".m{display:flex;flex-direction:column;align-items:flex-start;margin:4px 0}.m.me{align-items:flex-end}"
        + ".n{font-size:12px;color:#5a6981;margin:0 4px 2px}"
        + ".b{max-width:78%;background:#fff;border-radius:12px;padding:8px 12px;white-space:pre-wrap;"
        + "overflow-wrap:anywhere}.me .b{background:#dbebff}"
        + ".q{border-left:3px solid #0068ff;padding:2px 8px;margin-bottom:6px;color:#5a6981;font-size:13px}"
        + ".r{color:#c0392b;font-size:12px}.t{font-size:11px;color:#7d8a9e;margin-top:4px}"
        + ".b img{display:block;max-width:100%;max-height:320px;border-radius:8px}"
        + ".s{text-align:center;color:#5a6981;font-size:12px;margin:8px 0;white-space:pre-wrap}"
        + "footer{text-align:center;color:#5a6981;font-size:12px;padding:16px}a{color:#0068ff}";

    /** One message, as read from Zalo. Null strings are treated as empty. */
    static final class Entry {
        int type;
        long timeMillis;
        boolean mine;
        String senderUid;
        /** Resolved display name of the sender, or null when unknown. */
        String senderName;
        /** Message text ({@code vv3.f}); for non-text messages Zalo's own localized summary. */
        String text;
        /** Content title (caption, file name, card title). */
        String title;
        String href;
        /** Action of a "recommended" message, for example {@code recommened.link}. */
        String action;
        boolean folder;
        /** Text of the quoted message when this one is a reply, else null. */
        String quote;
        /** Recalled by the other side but kept on this device. */
        boolean recalledKept;
        /** Local media path of a photo message as Zalo reports it (the file may be gone), else null. */
        String localPath;
        /** Path of the photo inside the ZIP (for example {@code media/1.jpg}) once it is added, else null. */
        String photo;
    }

    static boolean isPhoto(int type) {
        return type == PHOTO || type == PHOTO_ALT || type == PHOTO_GROUP;
    }

    static String sender(Entry entry, boolean vi) {
        if (entry.mine) return vi ? "Bạn" : "You";
        String name = clean(entry.senderName);
        if (!name.isEmpty()) return name;
        String uid = clean(entry.senderUid);
        return "uid:" + (uid.isEmpty() ? "?" : uid);
    }

    /** The message content as plain text: text, or a placeholder for other message types. */
    static String body(Entry entry, boolean vi) {
        String text = clean(entry.text);
        String title = clean(entry.title);
        switch (entry.type) {
            case TEXT:
                return text;
            case PHOTO:
            case PHOTO_ALT:
            case PHOTO_GROUP:
                return withNote(vi ? "[Ảnh]" : "[Photo]", title);
            case DOODLE:
                return vi ? "[Hình vẽ]" : "[Doodle]";
            case VOICE:
                return vi ? "[Tin nhắn thoại]" : "[Voice message]";
            case STICKER:
                return "[Sticker]";
            case GIF:
                return "[GIF]";
            case VIDEO:
            case VIDEO_MEMO:
                return withNote("[Video]", title);
            case LIVE_VIDEO:
                return vi ? "[Video trực tiếp]" : "[Live video]";
            case FILE:
                return (entry.folder ? (vi ? "[Thư mục: " : "[Folder: ") : "[File: ") + (title.isEmpty() ? "?" : title) + "]";
            case LOCATION:
                return withNote(vi ? "[Vị trí]" : "[Location]", title);
            case LIVE_LOCATION:
                return vi ? "[Vị trí trực tiếp]" : "[Live location]";
            case ECARD:
                return withNote(vi ? "[Thiệp]" : "[Card]", text);
            case POLL:
                return withNote(vi ? "[Bình chọn]" : "[Poll]", title);
            case WEB_CONTENT:
            case WEB_CONTENT_V2:
            case LIST_ACTION:
                return withNote(vi ? "[Nội dung đặc biệt]" : "[Rich message]", title.isEmpty() ? text : title);
            case THEME:
                return vi ? "[Đổi chủ đề trò chuyện]" : "[Chat theme changed]";
            case SYSTEM:
                return withNote(vi ? "[Thông báo]" : "[Notice]", text);
            case RECALLED:
                return vi ? "[Đã thu hồi]" : "[Recalled]";
            case DECRYPT_FAILED_A:
            case DECRYPT_FAILED_B:
                return vi ? "[Không đọc được tin nhắn]" : "[Unreadable message]";
            case RECOMMENDED:
                return recommended(entry, vi, text, title);
            default:
                String label = vi ? "[Tin nhắn loại " + entry.type + "]" : "[Message type " + entry.type + "]";
                return withNote(label, text);
        }
    }

    private static String recommended(Entry entry, boolean vi, String text, String title) {
        String action = clean(entry.action);
        switch (action) {
            case "recommened.link": {
                String url = clean(entry.href);
                if (url.isEmpty()) url = text;
                if (url.isEmpty()) return title.isEmpty() ? (vi ? "[Liên kết]" : "[Link]") : title;
                return title.isEmpty() || title.equals(url) ? url : title + " (" + url + ")";
            }
            case "recommened.user":
            case "recommened.vip":
                return withNote(vi ? "[Danh thiếp]" : "[Contact card]", title);
            case "recommened.misscall":
                return vi ? "[Cuộc gọi nhỡ]" : "[Missed call]";
            case "recommened.calltime":
                return vi ? "[Cuộc gọi]" : "[Call]";
            case "recommened.groupcall":
                return vi ? "[Cuộc gọi nhóm]" : "[Group call]";
            default:
                return withNote(vi ? "[Tin nhắn loại " + RECOMMENDED + "]" : "[Message type " + RECOMMENDED + "]",
                    title.isEmpty() ? text : title);
        }
    }

    private static String withNote(String label, String note) {
        return note.isEmpty() ? label : label + " " + note;
    }

    /** One message: a bubble (left, or right for own messages), or a centered line for a system notice. */
    static String message(Entry entry, boolean group, boolean vi, SimpleDateFormat time) {
        String when = time.format(new Date(entry.timeMillis));
        if (entry.type == SYSTEM) {
            return "<div class=\"s\">" + linkify(body(entry, vi)) + " · " + when + "</div>\n";
        }
        StringBuilder out = new StringBuilder(entry.mine ? "<div class=\"m me\">" : "<div class=\"m\">");
        if (group && !entry.mine) out.append("<div class=\"n\">").append(escape(sender(entry, vi))).append("</div>");
        out.append("<div class=\"b\">");
        String quote = quote(entry.quote);
        if (!quote.isEmpty()) out.append("<div class=\"q\">").append(escape(quote)).append("</div>");
        if (entry.recalledKept) out.append("<span class=\"r\">").append(vi ? "[Đã thu hồi]" : "[Recalled]").append("</span> ");
        if (entry.photo != null) {
            String src = escape(entry.photo);
            out.append("<a href=\"").append(src).append("\"><img src=\"").append(src)
                .append("\" loading=\"lazy\" alt=\"").append(vi ? "Ảnh" : "Photo").append("\"></a>");
            String caption = clean(entry.title);
            if (!caption.isEmpty()) out.append(linkify(caption));
        } else {
            String body = body(entry, vi);
            if (isPhoto(entry.type)) body += vi ? " (không còn trên máy)" : " (not on this device)";
            out.append(linkify(body));
        }
        out.append("<div class=\"t\">").append(when).append("</div></div></div>\n");
        return out.toString();
    }

    static String day(String day) {
        return "<div class=\"day\"><span>" + escape(day) + "</span></div>\n";
    }

    static SimpleDateFormat format(String pattern, TimeZone zone) {
        SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
        format.setTimeZone(zone);
        return format;
    }

    /**
     * Page head and header block, up to the opening of the message list.
     *
     * @param count messages stored for the chat on this device, or a negative number when unknown
     */
    static String header(String chatName, boolean group, long exportTimeMillis, long count, int photos, int missing,
                         boolean vi, TimeZone zone) {
        String when = format("yyyy-MM-dd HH:mm", zone).format(new Date(exportTimeMillis)) + " (" + zone.getID() + ")";
        String total = count < 0 ? "?" : String.valueOf(count);
        String name = escape(clean(chatName));
        StringBuilder out = new StringBuilder("<!DOCTYPE html>\n<html lang=\"").append(vi ? "vi" : "en")
            .append("\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
            .append("<title>").append(name).append("</title><style>").append(CSS).append("</style></head><body><header>");
        if (vi) {
            out.append("<h1>Lịch sử chat Zalo</h1>");
            out.append("<p>Cuộc trò chuyện: ").append(name).append("</p>");
            out.append("<p>Loại: ").append(group ? "Nhóm" : "1-1").append("</p>");
            out.append("<p>Thời gian xuất: ").append(when).append("</p>");
            out.append("<p>Số tin nhắn: ").append(total).append("</p>");
            out.append("<p>Ảnh đã kèm: ").append(photos).append(" · Ảnh không còn trên máy: ").append(missing).append("</p>");
            out.append("<p>Lưu ý: Chỉ gồm tin nhắn đã đồng bộ trên thiết bị này</p>");
        } else {
            out.append("<h1>Zalo chat history</h1>");
            out.append("<p>Chat: ").append(name).append("</p>");
            out.append("<p>Type: ").append(group ? "Group" : "1-1").append("</p>");
            out.append("<p>Exported: ").append(when).append("</p>");
            out.append("<p>Messages: ").append(total).append("</p>");
            out.append("<p>Photos included: ").append(photos).append(" · Photos not on this device: ").append(missing).append("</p>");
            out.append("<p>Note: Only messages synced to this device are included</p>");
        }
        return out.append("</header><main>\n").toString();
    }

    static String footer(long exported, boolean vi) {
        return "</main><footer>" + (vi ? "Đã xuất " + exported + " tin nhắn" : "Exported " + exported + " messages")
            + "</footer></body></html>\n";
    }

    /** Escaped text with http(s) URLs turned into links. */
    static String linkify(String text) {
        Matcher matcher = URL.matcher(text);
        StringBuilder out = new StringBuilder();
        int last = 0;
        while (matcher.find()) {
            out.append(escape(text.substring(last, matcher.start())));
            String url = escape(matcher.group());
            out.append("<a href=\"").append(url).append("\">").append(url).append("</a>");
            last = matcher.end();
        }
        return out.append(escape(text.substring(last))).toString();
    }

    static String escape(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); index++) {
            char c = text.charAt(index);
            switch (c) {
                case '&': out.append("&amp;"); break;
                case '<': out.append("&lt;"); break;
                case '>': out.append("&gt;"); break;
                case '"': out.append("&quot;"); break;
                case '\'': out.append("&#39;"); break;
                default: out.append(c);
            }
        }
        return out.toString();
    }

    /** File extension of an image from its first bytes (JPEG, PNG, GIF, WebP, HEIF), or null when not an image. */
    static String imageExtension(byte[] head, int length) {
        if (length >= 3 && (head[0] & 0xff) == 0xff && (head[1] & 0xff) == 0xd8 && (head[2] & 0xff) == 0xff) return "jpg";
        if (length >= 4 && (head[0] & 0xff) == 0x89 && head[1] == 'P' && head[2] == 'N' && head[3] == 'G') return "png";
        if (length >= 4 && head[0] == 'G' && head[1] == 'I' && head[2] == 'F' && head[3] == '8') return "gif";
        if (length >= 12 && ascii(head, 0, "RIFF") && ascii(head, 8, "WEBP")) return "webp";
        if (length >= 12 && ascii(head, 4, "ftyp")
            && (ascii(head, 8, "heic") || ascii(head, 8, "heix") || ascii(head, 8, "mif1"))) return "heic";
        return null;
    }

    private static boolean ascii(byte[] bytes, int offset, String text) {
        for (int index = 0; index < text.length(); index++) {
            if (bytes[offset + index] != text.charAt(index)) return false;
        }
        return true;
    }

    /** {@code Zalo_<chat name>_<yyyyMMdd-HHmm>.zip}. */
    static String fileName(String chatName, long timeMillis, TimeZone zone) {
        return "Zalo_" + sanitize(chatName) + "_" + format("yyyyMMdd-HHmm", zone).format(new Date(timeMillis)) + ".zip";
    }

    /** A chat name made safe for a file name: no path or reserved characters, control characters or edge dots. */
    static String sanitize(String name) {
        String value = clean(name);
        StringBuilder out = new StringBuilder();
        int count = 0;
        boolean space = false;
        for (int index = 0; index < value.length() && count < FILE_NAME_LIMIT; ) {
            int point = value.codePointAt(index);
            index += Character.charCount(point);
            boolean blank = Character.isWhitespace(point) || Character.isISOControl(point);
            if (blank) {
                space = true;
                continue;
            }
            if (space && out.length() > 0) {
                out.append('_');
                count++;
            }
            space = false;
            boolean reserved = "\\/:*?\"<>|".indexOf(point) >= 0 || Character.isISOControl(point);
            out.appendCodePoint(reserved ? '_' : point);
            count++;
        }
        String result = out.toString();
        while (result.startsWith(".") || result.startsWith("_")) result = result.substring(1);
        while (result.endsWith(".") || result.endsWith("_")) result = result.substring(0, result.length() - 1);
        return result.isEmpty() ? "chat" : result;
    }

    private static String quote(String quote) {
        String value = clean(quote).replace('\n', ' ').replace('\r', ' ').replace("\"", "'");
        if (value.codePointCount(0, value.length()) > QUOTE_LIMIT) {
            value = value.substring(0, value.offsetByCodePoints(0, QUOTE_LIMIT)) + "…";
        }
        return value;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
