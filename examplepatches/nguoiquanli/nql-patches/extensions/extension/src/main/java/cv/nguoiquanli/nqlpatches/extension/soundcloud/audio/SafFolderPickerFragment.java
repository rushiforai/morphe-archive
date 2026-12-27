package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.DocumentsContract;

/** System document picker. No folder access or persistent URI grants required. */
public final class SafFolderPickerFragment extends Fragment {

    public interface Callback {
        void onFilePicked(Uri fileUri);
        void onCancelled();
    }

    private static final String FRAG_TAG = "morphe_saf_folder_picker";
    private static final int REQ_CODE = 0x4D41;

    private Callback callback;
    private boolean launched;

    public static void createFile(Activity activity, String mime, String title, Callback callback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (callback != null) callback.onCancelled();
            return;
        }
        FragmentManager fm = activity.getFragmentManager();
        Fragment old = fm.findFragmentByTag(FRAG_TAG);
        if (old != null) { callback.onCancelled(); return; }
        SafFolderPickerFragment frag = new SafFolderPickerFragment();
        Bundle args = new Bundle();
        args.putString("mime",mime);
        args.putString("title",title);
        frag.setArguments(args);
        frag.callback = callback;
        try {
            fm.beginTransaction().add(frag, FRAG_TAG).commitAllowingStateLoss();
            fm.executePendingTransactions();
        } catch (Throwable t) {
            if (callback != null) callback.onCancelled();
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRetainInstance(true);
        launched = savedInstanceState != null;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (callback == null) finish(null); else launchPickerIfNeeded();
    }

    private void launchPickerIfNeeded() {
        if (launched || !isAdded()) return;
        launched = true;
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(getArguments().getString("mime"))
                .putExtra(Intent.EXTRA_TITLE,getArguments().getString("title"));
        try {
            startActivityForResult(intent, REQ_CODE);
        } catch (Throwable t) {
            finish(null);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_CODE) return;
        Uri fileUri = (resultCode == Activity.RESULT_OK && data != null) ? data.getData() : null;
        finish(fileUri);
    }

    private void finish(Uri fileUri) {
        Callback cb = this.callback;
        this.callback = null;
        try {
            if (isAdded() && getFragmentManager() != null) {
                getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
            }
        } catch (Throwable ignored) {
        }
        if (cb != null) {
            if (fileUri != null) cb.onFilePicked(fileUri);
            else cb.onCancelled();
        }
    }

}
