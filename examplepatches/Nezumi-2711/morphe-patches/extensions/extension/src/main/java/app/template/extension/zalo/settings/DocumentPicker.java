package app.template.extension.zalo.settings;

import android.app.Activity;
import android.app.Fragment;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Headless fragment that runs one system document picker (create a new file or open an existing one)
 * and hands back the chosen Uri. Same pattern as the font picker: Zalo's activity is not ours, so the
 * result can only be received through a fragment added to it.
 */
public final class DocumentPicker extends Fragment {
    public interface Callback {
        /** Runs on the main thread, once per chosen document; not called when the user backs out. */
        void picked(Uri uri);
    }

    private static final String TAG = "DocumentPicker";
    private static final int REQUEST = 1095;

    private Callback callback;
    private boolean create;
    private boolean many;
    private String name;

    /** Asks where to save a new {@code name} file. Returns false when there is no Activity to host the picker. */
    public static boolean create(Context context, String name, String mimeType, Callback callback) {
        return start(context, true, false, name, mimeType, callback);
    }

    /** Asks for an existing file to read. Returns false when there is no Activity to host the picker. */
    public static boolean open(Context context, String mimeType, Callback callback) {
        return start(context, false, false, null, mimeType, callback);
    }

    /** {@link #open} for one or more files. */
    public static boolean openMany(Context context, String mimeType, Callback callback) {
        return start(context, false, true, null, mimeType, callback);
    }

    private static boolean start(Context context, boolean create, boolean many, String name, String mimeType,
            Callback callback) {
        Activity activity = ZaloEnv.activityOf(context);
        if (activity == null) return false;
        DocumentPicker fragment = new DocumentPicker();
        fragment.callback = callback;
        fragment.create = create;
        fragment.many = many;
        fragment.name = name;
        Bundle args = new Bundle();
        args.putString("mime", mimeType);
        fragment.setArguments(args);
        activity.getFragmentManager().beginTransaction().add(fragment, TAG).commit();
        return true;
    }

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null || callback == null) {
            // Recreated by the system: the callback is gone with the old instance.
            getFragmentManager().beginTransaction().remove(this).commit();
            return;
        }
        Intent intent = new Intent(create ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT);
        intent.setType(getArguments().getString("mime", "*/*"));
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        if (many) intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        if (create && name != null) intent.putExtra(Intent.EXTRA_TITLE, name);
        try {
            startActivityForResult(intent, REQUEST);
        } catch (ActivityNotFoundException failure) {
            NezumiLog.w(Patch.CORE, TAG, "no document picker", failure);
            getFragmentManager().beginTransaction().remove(this).commit();
        }
    }

    @Override public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST) return;
        Callback target = callback;
        callback = null;
        getFragmentManager().beginTransaction().remove(this).commit();
        if (resultCode != Activity.RESULT_OK || data == null || target == null) return;
        ClipData chosen = data.getClipData();
        if (many && chosen != null) {
            for (int index = 0; index < chosen.getItemCount(); index++) target.picked(chosen.getItemAt(index).getUri());
        } else if (data.getData() != null) {
            target.picked(data.getData());
        }
    }
}
