package dev.utaa.linimal.extension.features.unsend;

import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import dev.utaa.linimal.extension.features.chat.TimestampDecorationCoordinator;
import dev.utaa.linimal.extension.i18n.LinimalText;

/**
 * 送信取り消しされた相手のメッセージの時刻（{@code chat_ui_row_timestamp}）の下に「送信取消済」を描きます。
 *
 * <p>compound drawable・padding・gravity は {@link TimestampDecorationCoordinator} 経由で操作するため、
 * 上側の既読者表示（{@code ReceivedTimestampDecorator}）と競合しません。</p>
 *
 * <p>現在画面に出ている相手のメッセージ行を弱参照で追跡し、トークを開いたまま相手が送信取り消しした
 * 瞬間、初回非同期ロード完了時、および設定を OFF にした瞬間に即座に表示を反映します。</p>
 */
final class UnsentBadgeDecorator {
    static final String LABEL_TEXT = "送信取消済";

    private static final Object LOCK = new Object();
    private static final Map<TextView, TrackedRow> TRACKED = new WeakHashMap<>();

    private UnsentBadgeDecorator() {
    }

    private static final class TrackedRow {
        String chatId;
        long serverMessageId;
        boolean otherUserMessage;
    }

    /**
     * 行が bind されたときに呼びます。{@code showBadge} が true ならラベルを描き、false なら外します。
     * 他人の有効なサーバーメッセージであれば、画面を開いたまま後で取り消されたときの即時反映用に追跡します。
     */
    static void bind(
            TextView timestamp,
            String chatId,
            long serverMessageId,
            boolean isOtherUserMessage,
            boolean showBadge) {
        if (timestamp == null) {
            return;
        }
        synchronized (LOCK) {
            if (!isOtherUserMessage || chatId == null || chatId.isEmpty() || serverMessageId <= 0L) {
                TRACKED.remove(timestamp);
            } else {
                TrackedRow row = TRACKED.get(timestamp);
                if (row == null) {
                    row = new TrackedRow();
                    TRACKED.put(timestamp, row);
                }
                row.chatId = chatId;
                row.serverMessageId = serverMessageId;
                row.otherUserMessage = true;
            }
        }
        if (showBadge) {
            applyDrawable(timestamp);
        } else {
            TimestampDecorationCoordinator.clearBottom(timestamp);
        }
    }

    static void clear(TextView timestamp) {
        if (timestamp == null) {
            return;
        }
        synchronized (LOCK) {
            TRACKED.remove(timestamp);
        }
        TimestampDecorationCoordinator.clearBottom(timestamp);
    }

    /**
     * バックグラウンドスレッド等から送信取り消しが記録されたときに呼びます。
     * 現在ウィンドウへアタッチされている該当メッセージの行があれば、main thread へ post して即座にラベルを描きます。
     */
    static void notifyMessageUnsent(String chatId, long serverMessageId) {
        if (chatId == null || chatId.isEmpty() || serverMessageId <= 0L) {
            return;
        }
        List<TextView> matched = new ArrayList<>();
        synchronized (LOCK) {
            for (Map.Entry<TextView, TrackedRow> entry : TRACKED.entrySet()) {
                TextView view = entry.getKey();
                TrackedRow row = entry.getValue();
                if (view != null && row != null && row.otherUserMessage
                        && serverMessageId == row.serverMessageId
                        && chatId.equals(row.chatId)
                        && view.isAttachedToWindow()) {
                    matched.add(view);
                }
            }
        }
        for (TextView view : matched) {
            view.post(() -> {
                try {
                    if (!view.isAttachedToWindow()) {
                        return;
                    }
                    TrackedRow current;
                    synchronized (LOCK) {
                        current = TRACKED.get(view);
                    }
                    if (current != null && current.otherUserMessage
                            && serverMessageId == current.serverMessageId
                            && chatId.equals(current.chatId)
                            && KeepUnsentMessagesHooks.isFeatureEnabled()) {
                        applyDrawable(view);
                    }
                } catch (Throwable ignored) {
                    // 即時反映に失敗しても次の bind で表示されます。
                }
            });
        }
    }

    /**
     * 初回非同期ロード完了後に、現在表示中の行を再評価して該当行へラベルを反映します。
     */
    static void refreshVisible() {
        List<TextView> views = snapshotAttachedViews();
        for (TextView view : views) {
            view.post(() -> {
                try {
                    if (!view.isAttachedToWindow()) {
                        return;
                    }
                    TrackedRow current;
                    synchronized (LOCK) {
                        current = TRACKED.get(view);
                    }
                    if (current == null || !current.otherUserMessage || !KeepUnsentMessagesHooks.isFeatureEnabled()) {
                        TimestampDecorationCoordinator.clearBottom(view);
                        return;
                    }
                    if (UnsentMessageStore.shared().isUnsent(current.chatId, current.serverMessageId)) {
                        applyDrawable(view);
                    } else {
                        TimestampDecorationCoordinator.clearBottom(view);
                    }
                } catch (Throwable ignored) {
                    // 次の bind で再評価されます。
                }
            });
        }
    }

    /**
     * 設定が OFF になったときに呼び、現在表示中のすべての行から即座にラベルを取り除きます。
     */
    static void clearAllVisible() {
        List<TextView> views = snapshotAttachedViews();
        for (TextView view : views) {
            view.post(() -> {
                try {
                    TimestampDecorationCoordinator.clearBottom(view);
                } catch (Throwable ignored) {
                    // LINE の表示は続けます。
                }
            });
        }
    }

    private static List<TextView> snapshotAttachedViews() {
        List<TextView> views = new ArrayList<>();
        synchronized (LOCK) {
            for (TextView view : TRACKED.keySet()) {
                if (view != null && view.isAttachedToWindow()) {
                    views.add(view);
                }
            }
        }
        return views;
    }

    private static void applyDrawable(TextView timestamp) {
        String label = LinimalText.t(LABEL_TEXT);
        boolean alignEnd = TimestampDecorationCoordinator.isAlignEnd(timestamp);
        UnsentBadgeDrawable drawable = new UnsentBadgeDrawable(timestamp, label, alignEnd);
        if (drawable.isEmpty()) {
            TimestampDecorationCoordinator.clearBottom(timestamp);
            return;
        }
        TimestampDecorationCoordinator.setBottom(timestamp, drawable);
    }
}
