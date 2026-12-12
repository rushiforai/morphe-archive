package dev.utaa.linimal.extension.features.unsend;

/**
 * 送信取り消しされたメッセージを一意に識別するキー（chat ID と server message ID の組）の正規化。
 *
 * <p>Android API に依存しない純粋な値ロジックとして分離し、local JVM test で検証します。</p>
 */
final class UnsentMessageKey {
    private UnsentMessageKey() {
    }

    /**
     * 文字列の serverMessageId を正の long に変換します。不正な値・0 以下は -1 を返します。
     */
    static long parseServerMessageId(String value) {
        if (value == null) {
            return -1L;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return -1L;
        }
        try {
            long parsed = Long.parseLong(trimmed);
            return parsed > 0L ? parsed : -1L;
        } catch (NumberFormatException ignored) {
            return -1L;
        }
    }

    /**
     * 記録に使う正規キーを返します。chatId が空、制御文字（改行・タブ）を含む、または
     * serverMessageId が 0 以下のときは null です。
     */
    static String encode(String chatId, long serverMessageId) {
        if (chatId == null || chatId.isEmpty() || serverMessageId <= 0L) {
            return null;
        }
        for (int i = 0; i < chatId.length(); i++) {
            char c = chatId.charAt(i);
            if (c == '\n' || c == '\r' || c == '\t') {
                return null;
            }
        }
        return chatId + '\n' + serverMessageId;
    }
}
