package app.template.extension.zalo.labels;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** What one migration run did; {@link #summary()} is the text of the result dialog. */
final class MigrationResult {
    /** Folders turned into labels (all their conversations carry it) in this run. */
    int foldersDone;
    /** Conversations that carry their folder labels afterwards, in this run. */
    int conversationsDone;
    /** Folders left out because the account is at its label limit. */
    final List<String> skippedFolders = new ArrayList<>();
    /** Folders whose label or some conversation could not be set; a retry redoes them. */
    final List<String> failedFolders = new ArrayList<>();
    int failedConversations;
    /** Conversations in several folders that kept fewer labels than they were given. */
    int limitedConversations;
    /** Keys of every folder done so far (earlier runs included). */
    final Set<String> doneKeys = new LinkedHashSet<>();
    /** Every folder is done. */
    boolean complete;
    /** The label limit that applied. */
    int tagLimit;

    private static final int NAMES_SHOWN = 5;

    String summary() {
        StringBuilder out = new StringBuilder("Đã chuyển " + foldersDone + " thư mục, " + conversationsDone + " hội thoại.");
        if (!skippedFolders.isEmpty()) {
            out.append("\nBỏ qua vì đã đủ ").append(tagLimit).append(" thẻ: ").append(names(skippedFolders)).append('.');
        }
        if (!failedFolders.isEmpty()) {
            out.append("\nChưa chuyển được: ").append(names(failedFolders)).append('.');
        }
        if (failedConversations > 0) {
            out.append("\n").append(failedConversations).append(" hội thoại bị lỗi.");
        }
        if (limitedConversations > 0) {
            out.append("\nZalo chỉ giữ 1 thẻ cho mỗi hội thoại: ").append(limitedConversations)
                .append(" hội thoại thuộc nhiều thư mục chỉ còn một thẻ.");
        }
        if (!complete) {
            out.append("\nBấm \"Chuyển thư mục cũ\" trong Cài đặt Nezumi để thử lại phần còn lại.");
        }
        return out.toString();
    }

    private static String names(List<String> names) {
        StringBuilder out = new StringBuilder();
        for (int index = 0; index < names.size() && index < NAMES_SHOWN; index++) {
            if (index > 0) out.append(", ");
            out.append(names.get(index));
        }
        if (names.size() > NAMES_SHOWN) out.append(" và ").append(names.size() - NAMES_SHOWN).append(" thư mục khác");
        return out.toString();
    }
}
