package org.ungoogled.vietmap;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;

import java.lang.ref.WeakReference;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public final class ShareAlertsActivity extends Activity {
    private static final String PREFS = "vietmap_share_alerts";
    private static final String NOTICE = "notice_v1_accepted";
    private static final String GRANT = "recipient";
    private static final String WARNING = "Việc sử dụng phiên bản VIETMAP LIVE đã chỉnh sửa có thể dẫn đến việc "
            + "tài khoản bị khóa. Chúng tôi không chịu trách nhiệm nếu tài khoản của bạn bị khóa do sử dụng "
            + "phiên bản này.";
    private static WeakReference<Activity> noticeOwner = new WeakReference<>(null);

    public static void showStartupNotice(Activity activity) {
        if (accepted(activity) || activity.isFinishing() || noticeOwner.get() == activity) return;
        noticeOwner = new WeakReference<>(activity);
        showNotice(activity, () -> { }, activity::finishAndRemoveTask).setOnDismissListener(dialog -> {
            if (noticeOwner.get() == activity) noticeOwner.clear();
        });
    }

    private static AlertDialog showNotice(Activity activity, Runnable proceed, Runnable cancel) {
        return new AlertDialog.Builder(activity, android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("Thông báo về phiên bản chỉnh sửa")
                .setMessage(WARNING)
                .setCancelable(false)
                .setNegativeButton("Thoát", (dialog, which) -> cancel.run())
                .setPositiveButton("Tôi đã hiểu", (dialog, which) -> {
                    prefs(activity).edit().putBoolean(NOTICE, true).apply();
                    proceed.run();
                })
                .show();
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        String caller = getCallingPackage();
        String identity = identity(this, caller);
        if (identity == null) {
            finish();
            return;
        }
        Runnable proceed = () -> requestSharing(caller, identity);
        if (accepted(this)) proceed.run(); else showNotice(this, proceed, this::finish);
    }

    private void requestSharing(String caller, String identity) {
        boolean granted = identity.equals(grant(this));
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setTitle("Chia sẻ cảnh báo giao thông")
                .setMessage((granted ? "Đang chia sẻ với " : "Cho phép ")
                        + caller + (granted ? "." : " nhận cảnh báo, khoảng cách và tốc độ từ VIETMAP LIVE?"))
                .setOnCancelListener(ignored -> finish());
        if (granted) {
            dialog.setNegativeButton("Thu hồi quyền", (ignored, which) -> {
                prefs(this).edit().remove(GRANT).apply();
                ShareAlertsService.accessChanged();
                finish();
            });
            dialog.setPositiveButton("Đóng", (ignored, which) -> finish());
        } else {
            dialog.setNegativeButton("Từ chối", (ignored, which) -> finish());
            dialog.setPositiveButton("Cho phép", (ignored, which) -> {
                prefs(this).edit().putString(GRANT, identity).apply();
                ShareAlertsService.accessChanged();
                setResult(RESULT_OK);
                finish();
            });
        }
        dialog.show();
    }

    static boolean accepted(Context context) {
        return prefs(context).getBoolean(NOTICE, false);
    }

    static String grant(Context context) {
        return accepted(context) ? prefs(context).getString(GRANT, null) : null;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    @SuppressWarnings("deprecation")
    static String identity(Context context, String pkg) {
        if (pkg == null) return null;
        try {
            PackageManager pm = context.getPackageManager();
            Signature[] signers;
            if (Build.VERSION.SDK_INT >= 28) {
                android.content.pm.SigningInfo info = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo;
                signers = info == null ? null : info.getApkContentsSigners();
            } else {
                signers = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures;
            }
            if (signers == null || signers.length == 0) return null;
            String[] fingerprints = new String[signers.length];
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            for (int i = 0; i < signers.length; i++) {
                fingerprints[i] = Base64.encodeToString(sha256.digest(signers[i].toByteArray()), Base64.NO_WRAP);
            }
            Arrays.sort(fingerprints);
            return pkg + "|" + String.join(",", fingerprints);
        } catch (PackageManager.NameNotFoundException | NoSuchAlgorithmException | SecurityException e) {
            return null;
        }
    }
}
