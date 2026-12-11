package app.template.extension.zalo.export;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/** Headless fragment that shows the system "save as" picker and hands the chosen document to {@link ExportJob}. */
public final class ExportPicker extends Fragment {
    private static final String TAG = "ExportPicker";
    private static final int CREATE_DOCUMENT = 0x4e85;

    private String threadId;
    private String chatName;
    private boolean group;
    private boolean vi;

    static boolean show(Activity activity, String threadId, String chatName, boolean group, boolean vi) {
        if (activity.isFinishing() || (Build.VERSION.SDK_INT >= 26 && activity.getFragmentManager().isStateSaved())) return false;
        ExportPicker fragment = new ExportPicker();
        fragment.threadId = threadId;
        fragment.chatName = chatName;
        fragment.group = group;
        fragment.vi = vi;
        activity.getFragmentManager().beginTransaction().add(fragment, "nezumi-export-picker").commit();
        return true;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null || threadId == null) {
            // Recreated by the system: the pending request is gone.
            getFragmentManager().beginTransaction().remove(this).commit();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/zip");
        intent.putExtra(Intent.EXTRA_TITLE, ChatExport.defaultFileName(chatName));
        try {
            startActivityForResult(intent, CREATE_DOCUMENT);
        } catch (ActivityNotFoundException failure) {
            NezumiLog.w(Patch.EXPORT_CHAT_HISTORY, TAG, "no document picker", failure);
            Toast.makeText(getActivity(), vi ? "Không thể mở trình chọn tệp" : "Cannot open the file picker", Toast.LENGTH_SHORT).show();
            getFragmentManager().beginTransaction().remove(this).commit();
        }
    }

    @Override public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != CREATE_DOCUMENT) return;
        Activity activity = getActivity();
        Uri uri = data == null ? null : data.getData();
        if (resultCode == Activity.RESULT_OK && uri != null && activity != null && threadId != null) {
            try {
                ExportJob.start(activity, uri, threadId, chatName, group, vi);
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.EXPORT_CHAT_HISTORY, TAG, "export could not start", failure);
                Context context = activity;
                Toast.makeText(context, vi ? "Không thể xuất lịch sử chat" : "Cannot export the chat", Toast.LENGTH_SHORT).show();
            }
        }
        getFragmentManager().beginTransaction().remove(this).commit();
    }
}
