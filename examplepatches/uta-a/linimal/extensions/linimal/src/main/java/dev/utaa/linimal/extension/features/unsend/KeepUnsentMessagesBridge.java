package dev.utaa.linimal.extension.features.unsend;

import android.content.Context;

import java.lang.reflect.Method;

/**
 * LINE の難読化された型を扱う static method の器です。中身は build 時に patch が生成します。
 *
 * <ul>
 *   <li>{@code interceptMainDestroy(handler, u0, ee)Object}: 通常チャットの
 *       {@code NOTIFIED_DESTROY_MESSAGE} を処理する直前に呼ばれ、保持する場合は成功結果を返します。</li>
 *   <li>{@code interceptMainSyncUpdate(incoming, existing)Object}: サーバー同期で既存メッセージを
 *       UNSENT へ上書きする直前に呼ばれ、保持する場合は Skip 結果を返します。</li>
 *   <li>{@code shouldKeepSquareUnsent(taskDeps, chatIdWrapper, messageData)Z}: オープンチャットの
 *       送信取り消し処理の直前に呼ばれ、相手のメッセージを保持する場合に true を返します。</li>
 *   <li>{@code onMessageBound(this, ...)}: メッセージ行の bind 入口で呼ばれ、時刻の TextView と
 *       メッセージ情報を {@link KeepUnsentMessagesHooks} へ渡します。</li>
 *   <li>{@code myMid(Context)String}: LINE 自身の helper で、このアカウントの mid を返します。</li>
 * </ul>
 */
public final class KeepUnsentMessagesBridge {
    static final String OWN_MID_METHOD_NAME = "myMid";

    private static volatile Method ownMidMethod;
    private static volatile boolean ownMidMethodResolved;

    private KeepUnsentMessagesBridge() {
    }

    /** このアカウントの mid。生成メソッドがない build や、取得に失敗した場合は null です。 */
    static String requestOwnMid(Context context) {
        if (context == null) {
            return null;
        }
        if (!ownMidMethodResolved) {
            Method found = null;
            try {
                Method candidate = KeepUnsentMessagesBridge.class.getDeclaredMethod(
                        OWN_MID_METHOD_NAME, Context.class);
                if (candidate.getReturnType() == String.class) {
                    candidate.setAccessible(true);
                    found = candidate;
                }
            } catch (Throwable ignored) {
                found = null;
            }
            ownMidMethod = found;
            ownMidMethodResolved = true;
        }
        Method method = ownMidMethod;
        if (method == null) {
            return null;
        }
        try {
            Context appContext = context.getApplicationContext();
            Object result = method.invoke(null, appContext != null ? appContext : context);
            return result instanceof String ? (String) result : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
