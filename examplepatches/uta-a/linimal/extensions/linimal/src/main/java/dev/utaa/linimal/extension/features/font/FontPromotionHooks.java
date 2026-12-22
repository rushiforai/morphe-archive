package dev.utaa.linimal.extension.features.font;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import dev.utaa.linimal.extension.config.LinimalConfig;
import dev.utaa.linimal.extension.config.LinimalConfigHealth;
import dev.utaa.linimal.extension.i18n.LinimalText;

/** フォント設定の配信ポップアップ・加入バナー・適用時の加入案内だけを対象にします。 */
public final class FontPromotionHooks {
    private FontPromotionHooks() {
    }

    public static boolean shouldHidePromotion() {
        try {
            LinimalConfig config = LinimalConfig.get();
            return canHide(config.getRuntimeHealth(), config.isFontPremiumPromotionSuppressionEnabled());
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean allowCmsPopup(boolean original) {
        return original && !shouldHidePromotion();
    }

    /** LINE が加入を必要と判定した後、メインスレッドの Handler がトーストの表示依頼を受け付けた時点でダイアログを省きます。 */
    public static boolean replacePromotionDialog() {
        return replacePromotionDialog(shouldHidePromotion(), FontPromotionHooks::postNotice);
    }

    interface ToastPoster {
        boolean post(String message);
    }

    static boolean replacePromotionDialog(boolean enabled, ToastPoster poster) {
        try {
            return enabled && poster.post(LinimalText.t("このフォントの利用には対象のプランへの加入が必要です。"));
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean postNotice(String message) {
        Context context = FontContext.currentApplication();
        if (context == null) {
            return false;
        }
        return new Handler(Looper.getMainLooper()).post(() -> {
            try {
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
                // post 成功後は元のダイアログに戻せないため、表示失敗で LINE を止めないようにします。
            }
        });
    }

    static boolean canHide(LinimalConfigHealth health, boolean enabled) {
        return health == LinimalConfigHealth.OK && enabled;
    }
}
