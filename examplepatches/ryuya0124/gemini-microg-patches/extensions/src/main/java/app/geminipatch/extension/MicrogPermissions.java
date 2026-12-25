package app.geminipatch.extension;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DialogFragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.os.Bundle;
import java.util.ArrayList;

/** Runtime code merged into Google; no dependency on the patcher's runtime. */
public final class MicrogPermissions {
    private static final String EXTENDED = MicrogConfig.ACCESS;
    private static final String PROVIDER = MicrogConfig.PACKAGE;
    private static final String PREFS = "morphe_microg_permissions" + MicrogConfig.PREF_SUFFIX;
    private static final String DECIDED = "explanation_decided_v1";
    private static final String TAG = "morphe.microg.account.permissions";

    private MicrogPermissions() {}

    private static String[] missingPermissions(Activity activity) {
        try {
            if (!activity.getPackageManager().getApplicationInfo(PROVIDER, 0).enabled) return new String[0];
            PermissionInfo permission = activity.getPackageManager().getPermissionInfo(EXTENDED, 0);
            if (!PROVIDER.equals(permission.packageName)
                    || (permission.protectionLevel & PermissionInfo.PROTECTION_MASK_BASE)
                    != PermissionInfo.PROTECTION_DANGEROUS) return new String[0];
        } catch (PackageManager.NameNotFoundException unavailable) {
            // Retry on a later launch after microG is installed in this profile.
            return new String[0];
        }
        ArrayList<String> missing = new ArrayList<>();
        for (String permission : new String[] {Manifest.permission.GET_ACCOUNTS, EXTENDED}) {
            if (activity.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
                missing.add(permission);
            }
        }
        return missing.toArray(new String[0]);
    }

    public static void onCreate(Activity activity) {
        // The Google host owns this task. Some launchers use its task label instead of the activity label.
        if ("com.google.android.apps.search.assistant.surfaces.voice.robin.main.MainActivity"
                .equals(activity.getComponentName().getClassName())) {
            try {
                CharSequence title = activity.getPackageManager()
                        .getActivityInfo(activity.getComponentName(), 0).loadLabel(activity.getPackageManager());
                if (title != null && title.length() != 0) {
                    activity.setTaskDescription(new ActivityManager.TaskDescription(title.toString()));
                }
            } catch (PackageManager.NameNotFoundException ignored) {
                // The activity's manifest label remains the system default.
            }
        }
        MicrogUpdates.check(activity, TAG);
        AccountRefresh.install(activity);
        if (activity.isFinishing() || activity.isDestroyed()
                || missingPermissions(activity).length == 0
                || activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(DECIDED, false)) return;
        FragmentManager manager = activity.getFragmentManager();
        if (!manager.isDestroyed() && !manager.isStateSaved() && manager.findFragmentByTag(TAG) == null) {
            new PermissionDialog().show(manager, TAG);
        }
    }

    /** Native DialogFragment handles rotation and activity destruction. */
    public static final class PermissionDialog extends DialogFragment implements DialogInterface.OnClickListener {
        public PermissionDialog() {}

        @Override public void onStart() {
            super.onStart();
            Activity activity = getActivity();
            if (activity == null || missingPermissions(activity).length == 0
                    || activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(DECIDED, false)) {
                dismissAllowingStateLoss();
            }
        }

        @Override public Dialog onCreateDialog(Bundle savedInstanceState) {
            String title;
            String message;
            String next;
            String later;
            String language = getActivity().getResources().getConfiguration().getLocales().get(0).getLanguage();
            switch (language) {
                case "ja":
                    title = "Geminiのアカウントへのアクセス";
                    message = "microGでGoogleアカウントを使うために、次の画面で権限を確認します。「連絡先」や「不明な操作」と表示される場合がありますが、この設定で求めるのはアカウントへのアクセスです。後で許可する場合は、Androidのアプリ情報から権限を変更できます。";
                    next = "次へ";
                    later = "後で";
                    break;
                case "ko":
                    title = "Gemini 계정 접근";
                    message = "microG에서 Google 계정을 사용하려면 다음 화면에서 접근 권한을 확인해 주세요. Android에서는 권한 이름이 ‘연락처’ 또는 ‘알 수 없는 작업’으로 표시될 수 있습니다. 나중에 Android의 앱 정보에서 권한을 변경할 수 있습니다.";
                    next = "계속";
                    later = "나중에";
                    break;
                default:
                    title = "Account access for Gemini";
                    message = "The next screens ask for access to your Google account through microG. Android may call these permissions Contacts and an unknown action. This setup requests account access. You can choose Not now and change permissions later in Android app info.";
                    next = "Continue";
                    later = "Not now";
            }
            if (!"ja".equals(language) && !"ko".equals(language) && !"en".equals(language)) {
                AccountText labels = new AccountText(getActivity());
                title = "Gemini · microG";
                message = labels.access;
                next = getActivity().getString(android.R.string.ok);
                later = labels.later;
            }
            return new AlertDialog.Builder(getActivity())
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton(next, this)
                    .setNegativeButton(later, this)
                    .create();
        }

        private void rememberDecision() {
            Activity activity = getActivity();
            if (activity != null) activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putBoolean(DECIDED, true).apply();
        }

        @Override public void onClick(DialogInterface dialog, int which) {
            rememberDecision();
            Activity activity = getActivity();
            if (which == DialogInterface.BUTTON_POSITIVE && activity != null
                    && !activity.isFinishing() && !activity.isDestroyed()) {
                String[] missing = missingPermissions(activity);
                if (missing.length != 0) activity.requestPermissions(missing, 0x6d47);
            }
        }

        @Override public void onCancel(DialogInterface dialog) {
            rememberDecision();
            super.onCancel(dialog);
        }
    }
}
