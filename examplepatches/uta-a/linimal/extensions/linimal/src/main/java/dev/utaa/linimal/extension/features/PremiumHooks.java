package dev.utaa.linimal.extension.features;

import android.content.Context;
import android.widget.Toast;

import dev.utaa.linimal.extension.config.LinimalConfig;

/** Premium 誘導 hook が参照する唯一の判定入口。 */
public final class PremiumHooks {
    private static volatile Context application;

    private PremiumHooks() {
    }

    public static void initialize(Context context) {
        application = context.getApplicationContext();
    }

    /** 期限超過の案内を表示できたときだけ、登録・アップグレードのポップアップを置き換えます。 */
    public static boolean replaceTimeoutPromotion(int messageId) {
        Context context = application;
        return context != null && replaceTimeoutPromotion(shouldSuppressUnsendPromotion(),
                () -> Toast.makeText(context, messageId, Toast.LENGTH_SHORT).show());
    }

    static boolean replaceTimeoutPromotion(boolean enabled, Runnable notifyTimeout) {
        if (!enabled) return false;
        try {
            notifyTimeout.run();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * 注入点。送信取消の Premium 案内の表示だけを抑制するかどうかを返します。
     * 設定が読めない場合は元の動作を維持します。
     */
    public static boolean shouldSuppressUnsendPromotion() {
        try {
            return LinimalConfig.get().isPremiumSuppressionEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }
}
