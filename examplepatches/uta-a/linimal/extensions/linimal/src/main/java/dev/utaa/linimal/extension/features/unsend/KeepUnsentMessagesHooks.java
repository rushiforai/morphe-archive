package dev.utaa.linimal.extension.features.unsend;

import android.content.Context;
import android.widget.TextView;

import dev.utaa.linimal.extension.config.LinimalConfig;

/**
 * 相手が送信取り消ししたメッセージを残す機能の runtime 入口。
 *
 * <p>すべての入口は fail-open です。設定 OFF・未初期化・適用不可・例外時は必ず false を返し、
 * LINE 本来の送信取り消し処理と表示を維持します。</p>
 */
public final class KeepUnsentMessagesHooks {
    interface FeatureEnabledProvider {
        boolean isEnabled();
    }

    interface Clock {
        long nowMillis();
    }

    interface OwnMidProvider {
        String getOwnMid();
    }

    interface UiNotifier {
        void onUnsent(String chatId, long serverMessageId);
    }

    private static volatile Context appContext;
    private static volatile FeatureEnabledProvider featureEnabledProvider =
            () -> LinimalConfig.get().isKeepUnsentMessagesEnabled();
    private static volatile Clock clock = System::currentTimeMillis;
    private static volatile OwnMidProvider ownMidProvider =
            () -> KeepUnsentMessagesBridge.requestOwnMid(appContext);
    private static volatile UiNotifier uiNotifier = UnsentBadgeDecorator::notifyMessageUnsent;

    private KeepUnsentMessagesHooks() {
    }

    public static void initialize(Context context) {
        if (context == null) {
            return;
        }
        Context applicationContext = context.getApplicationContext();
        appContext = applicationContext != null ? applicationContext : context;
        UnsentMessageStore.initialize(appContext, UnsentBadgeDecorator::refreshVisible);
    }

    /** テスト用。依存 seam を差し替えます。 */
    static void setDependenciesForTesting(
            FeatureEnabledProvider testFeatureEnabledProvider,
            Clock testClock,
            OwnMidProvider testOwnMidProvider,
            UiNotifier testUiNotifier) {
        featureEnabledProvider = testFeatureEnabledProvider != null
                ? testFeatureEnabledProvider
                : () -> LinimalConfig.get().isKeepUnsentMessagesEnabled();
        clock = testClock != null ? testClock : System::currentTimeMillis;
        ownMidProvider = testOwnMidProvider != null
                ? testOwnMidProvider
                : () -> KeepUnsentMessagesBridge.requestOwnMid(appContext);
        uiNotifier = testUiNotifier != null ? testUiNotifier : UnsentBadgeDecorator::notifyMessageUnsent;
    }

    /**
     * 機能が現在有効かどうかを返します。patch が生成する bridge の先頭でも利用し、
     * 設定 OFF 時に不要な DB 照会や追加処理へ入らないようにします。
     */
    public static boolean isFeatureEnabled() {
        try {
            return featureEnabledProvider.isEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * 設定が OFF になった（または fail-open に転じた）ときに {@link LinimalConfig} から呼ばれます。
     * 現在表示中の行に付いている「送信取消済」ラベルを即座に取り除きます。
     */
    public static void onFeatureDisabled() {
        try {
            UnsentBadgeDecorator.clearAllVisible();
        } catch (Throwable ignored) {
            // 次の bind で解除されます。
        }
    }

    /**
     * 通常チャット（1対1・グループ・複数人・公式アカウント）で相手からの送信取り消し通知
     * （{@code NOTIFIED_DESTROY_MESSAGE}、通常・サイレント両方）を受けたときに呼ばれます。
     *
     * @return メッセージを端末へ残す（LINE の削除処理を抑止する）場合は true
     */
    public static boolean shouldKeepMainUnsent(String chatId, String serverMessageIdText) {
        try {
            if (!isFeatureEnabled()) {
                return false;
            }
            long serverMessageId = UnsentMessageKey.parseServerMessageId(serverMessageIdText);
            if (UnsentMessageKey.encode(chatId, serverMessageId) == null) {
                return false;
            }
            recordAndNotify(chatId, serverMessageId);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * 通常チャットのサーバー同期で、既存の通常メッセージを UNSENT へ上書きしようとしたときに呼ばれます。
     * 自分が送信したメッセージは公式どおり消すため false を返します。
     *
     * @return 既存メッセージを上書きせず残す場合は true
     */
    public static boolean shouldKeepMainSyncUnsent(
            String chatId, long serverMessageId, String existingSenderMid) {
        try {
            if (!isFeatureEnabled()) {
                return false;
            }
            if (UnsentMessageKey.encode(chatId, serverMessageId) == null) {
                return false;
            }
            if (isOwnMainMessage(existingSenderMid, ownMidProvider.getOwnMid())) {
                return false;
            }
            recordAndNotify(chatId, serverMessageId);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * オープンチャットでメッセージの送信取り消し処理が走るときに呼ばれます。
     * 自分のメッセージ判定は LINE 本体（{@code UpdateToUnsentSquareMessageTask}）と同じ条件です。
     *
     * @return 相手のメッセージを残す（削除・システムメッセージ挿入・通知消去を抑止する）場合は true
     */
    public static boolean shouldKeepSquareUnsent(
            String chatId,
            long serverMessageId,
            String senderId,
            boolean isNormalMessage,
            String myMemberId) {
        try {
            if (!isFeatureEnabled()) {
                return false;
            }
            if (UnsentMessageKey.encode(chatId, serverMessageId) == null) {
                return false;
            }
            if (isOwnSquareMessage(senderId, isNormalMessage, myMemberId)) {
                return false;
            }
            recordAndNotify(chatId, serverMessageId);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * メッセージ行の bind 入口で呼ばれます。相手のメッセージが送信取り消し済みとして記録されているとき、
     * 時刻の下に「送信取消済」ラベルを表示します。
     */
    public static void onMessageBound(
            TextView timestamp,
            String chatId,
            long serverMessageId,
            boolean isOtherUserMessage) {
        if (timestamp == null) {
            return;
        }
        try {
            if (appContext == null && timestamp.getContext() != null) {
                initialize(timestamp.getContext());
            }
            if (!isFeatureEnabled()) {
                UnsentBadgeDecorator.clear(timestamp);
                return;
            }
            boolean showBadge = isOtherUserMessage
                    && UnsentMessageStore.shared().isUnsent(chatId, serverMessageId);
            UnsentBadgeDecorator.bind(timestamp, chatId, serverMessageId, isOtherUserMessage, showBadge);
        } catch (Throwable ignored) {
            try {
                UnsentBadgeDecorator.clear(timestamp);
            } catch (Throwable ignoredClear) {
                // LINE の bind は続けます。
            }
        }
    }

    /**
     * 通常チャットの既存メッセージが自分の送信メッセージかどうかを判定します。
     * LINE 本体の {@code ChatHistoryMessageData.isMyMessage} と同じく、senderMid が空、または
     * 自分の mid と一致するときに自分とみなします。
     */
    static boolean isOwnMainMessage(String senderMid, String ownMid) {
        if (senderMid == null || senderMid.isEmpty()) {
            return true;
        }
        return ownMid != null && !ownMid.isEmpty() && senderMid.equals(ownMid);
    }

    /**
     * オープンチャットの既存メッセージが自分の送信メッセージかどうかを判定します。
     * LINE 本体の {@code UpdateToUnsentSquareMessageTask} と同じく、{@code isNormalMessage} が true かつ
     * {@code senderId} が空または自分のメンバー ID と一致するときに自分とみなします。
     */
    static boolean isOwnSquareMessage(String senderId, boolean isNormalMessage, String myMemberId) {
        if (!isNormalMessage) {
            return false;
        }
        if (senderId == null || senderId.isEmpty()) {
            return true;
        }
        return myMemberId != null && !myMemberId.isEmpty() && senderId.equals(myMemberId);
    }

    private static void recordAndNotify(String chatId, long serverMessageId) {
        UnsentMessageStore.shared().record(chatId, serverMessageId, clock.nowMillis());
        try {
            uiNotifier.onUnsent(chatId, serverMessageId);
        } catch (Throwable ignored) {
            // UI 通知に失敗してもメッセージの保持自体は成功させます。
        }
    }
}
