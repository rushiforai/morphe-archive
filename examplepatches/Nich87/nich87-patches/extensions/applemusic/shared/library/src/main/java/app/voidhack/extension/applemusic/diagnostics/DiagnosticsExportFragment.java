package app.voidhack.extension.applemusic.diagnostics;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import java.io.File;

import static app.voidhack.extension.applemusic.settings.PatchSettings.label;

@SuppressWarnings("deprecation")
public final class DiagnosticsExportFragment extends Fragment {
    private static final String TAG = "Nich87DiagnosticsExport";
    private static final String PENDING = "pending_export";
    private static final int SAVE = 0x5644;
    private PendingExport pending;
    private boolean preparing;

    private static File directory(Activity activity) {
        return new File(activity.getCacheDir(), "voidhack_diagnostics");
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) pending = PendingExport.restore(directory(getActivity()), state.getString(PENDING));
    }

    @Override public void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (pending != null) state.putString(PENDING, pending.name());
    }

    static void save(Activity activity, String content) {
        try {
            FragmentManager manager = activity.getFragmentManager();
            DiagnosticsExportFragment fragment = (DiagnosticsExportFragment) manager.findFragmentByTag(TAG);
            if (fragment == null) {
                fragment = new DiagnosticsExportFragment();
                manager.beginTransaction().add(fragment, TAG).commit();
                manager.executePendingTransactions();
            }
            if (fragment.pending == null && !fragment.preparing) fragment.prepare(activity, content);
        } catch (RuntimeException error) {
            toast(activity, "diagnostic_error");
        }
    }

    private void prepare(Activity activity, String content) {
        preparing = true;
        new Thread(() -> {
            try {
                PendingExport snapshot = PendingExport.create(directory(activity), content);
                activity.runOnUiThread(() -> launch(activity, snapshot));
            } catch (Exception error) {
                activity.runOnUiThread(() -> {
                    preparing = false;
                    toast(activity, "diagnostic_error");
                });
            }
        }, "Nich87 prepare export").start();
    }

    private void launch(Activity activity, PendingExport snapshot) {
        preparing = false;
        if (!isResumed() || activity.isFinishing() || activity.isDestroyed()) {
            snapshot.discard();
            return;
        }
        pending = snapshot;
        try {
            startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain")
                    .putExtra(Intent.EXTRA_TITLE, "Nich87-" + System.currentTimeMillis() + ".txt"), SAVE);
        } catch (RuntimeException error) {
            pending = null;
            snapshot.discard();
            toast(activity, "diagnostic_error");
        }
    }

    @Override public void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != SAVE) return;
        PendingExport snapshot = pending;
        pending = null;
        Activity activity = getActivity();
        Uri uri = data == null ? null : data.getData();
        if (activity == null || result != Activity.RESULT_OK || snapshot == null
                || uri == null || !"content".equals(uri.getScheme())) {
            if (snapshot != null) snapshot.discard();
            if (activity != null && result == Activity.RESULT_OK) toast(activity, "diagnostic_error");
            return;
        }
        new Thread(() -> {
            try {
                snapshot.exportTo(() -> activity.getContentResolver().openOutputStream(uri, "wt"));
            } catch (Exception error) {
                activity.runOnUiThread(() -> toast(activity, "diagnostic_error"));
                return;
            }
            activity.runOnUiThread(() -> toast(activity, "exported_logs"));
        }, "Nich87 export").start();
    }

    private static void toast(Activity activity, String key) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        Toast.makeText(activity, label(activity, key), Toast.LENGTH_SHORT).show();
    }
}
