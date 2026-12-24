package app.template.extension.zalo.vault;

import android.content.Context;
import android.text.format.DateFormat;
import android.text.format.DateUtils;

import java.util.Date;

/** Words for files, shared by the pages of the backup vault. */
final class VaultLabels {
    private VaultLabels() { }

    static String count(long count, boolean vi) {
        return VaultStatus.number(count, vi) + (vi ? " tệp" : count == 1 ? " file" : " files");
    }

    /** By {@link VaultEntry.Kind}. */
    static String[] kindNames(boolean vi) {
        return vi ? new String[] { "Video", "Ảnh", "Tệp", "Ghi âm", "Tin nhắn", "Chưa rõ" }
            : new String[] { "Video", "Photo", "File", "Voice", "Messages", "Unknown" };
    }

    static String chatName(VaultEntry entry, boolean vi) {
        return entry.hasChat() ? ZVaultSettings.displayName(entry.owner, entry.name, vi) : vi ? "Chưa rõ nguồn" : "Unknown origin";
    }

    static String date(Context context, VaultEntry entry) {
        return DateFormat.getDateFormat(context).format(new Date(entry.time()));
    }

    /** For {@link ZaloUi#icon}. */
    static String icon(VaultEntry.Kind kind) {
        switch (kind) {
            case PHOTO: return "photo";
            case VIDEO: return "video";
            case VOICE: return "voice_to_text";
            case FILE: return "file";
            default: return "info_circle";
        }
    }

    /** "5 min. ago". */
    static String ago(long at) {
        return DateUtils.getRelativeTimeSpanString(at, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE).toString();
    }
}
