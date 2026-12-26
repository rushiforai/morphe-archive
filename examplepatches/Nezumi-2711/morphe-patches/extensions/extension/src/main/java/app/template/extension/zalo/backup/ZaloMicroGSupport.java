/*
 * Derived from zeldrisho/morphe-patches (GPL-3.0):
 * extensions/zalo/src/main/java/com/zeldrisho/zalo/extension/ZaloMicroGSupport.java
 * Modified by Nezumi-2711 on <2026-10-20>: simplified (no test seams, no refresh coalescing),
 * repackaged as app.template.extension.zalo.backup.
 */

package app.template.extension.zalo.backup;

import android.accounts.Account;
import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.lang.ref.WeakReference;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.update.MicroGPrompt;

public final class ZaloMicroGSupport {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ZaloMicroGSupport() {}

    /** Before Zalo's Google account picker: whether microG can answer it; if not, tells the user what to do. */
    public static boolean checkGmsCore(Activity activity) {
        if (activity == null || MicroG.isUsable(activity, MicroG.packageName())) return true;
        try {
            if (MicroG.isUsable(activity, MicroG.PACKAGE) || MicroG.isUsable(activity, MicroG.OLD_PACKAGE)) {
                // Installed or removed since Zalo started; the choice is made once per process.
                Toast.makeText(activity, ZaloEnv.isVietnamese(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, activity)
                    ? "Hãy buộc dừng rồi mở lại Zalo để dùng MicroG vừa cài."
                    : "Force stop Zalo and open it again to use the MicroG you installed.", Toast.LENGTH_LONG).show();
            } else {
                MicroGPrompt.showMissing(activity);
            }
        } catch (RuntimeException failure) {
            NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, "ZaloMicroGSupport", "microG dialog failed", failure);
        }
        return false;
    }

    /** The account the picker preselects. Zalo rejects any other one when an existing backup is linked to {@code email}. */
    public static Account requestedAccount(String email) {
        return email == null || email.isEmpty() ? null : new Account(email, MicroG.accountType());
    }

    public static void scheduleAccountRefresh(Object view, String accountName) {
        if (view == null || accountName == null || accountName.isEmpty()) return;
        WeakReference<Object> reference = new WeakReference<>(view);
        MAIN.postDelayed(() -> {
            Object target = reference.get();
            if (target == null) return;
            try {
                java.lang.reflect.Method refresh = target.getClass().getMethod("S6", String.class);
                refresh.invoke(target, accountName);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                NezumiLog.w(Patch.REPLACE_GOOGLE_SERVICES_VIA_MICROG, "ZaloMicroGSupport", "account list refresh unavailable (S6)", failure);
            }
        }, 250);
    }
}